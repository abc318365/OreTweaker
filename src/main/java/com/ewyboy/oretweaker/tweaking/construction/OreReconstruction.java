package com.ewyboy.oretweaker.tweaking.construction;

import com.ewyboy.oretweaker.json.objects.OreEntry;
import com.ewyboy.oretweaker.util.ResourceIds;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Rebuilds the 3.x placement sequence without mutating the frozen worldgen registries. */
public final class OreReconstruction {
    public static Block block(ResourceLocation id) {
        if (!ForgeRegistries.BLOCKS.containsKey(id)) {
            throw new IllegalArgumentException("Unknown block " + id);
        }
        return ForgeRegistries.BLOCKS.getValue(id);
    }

    public static PlacedFeature build(OreEntry entry, String filler, boolean autoDeepslate) {
        ResourceLocation id = ResourceIds.parse(entry.getOre());
        Block ore = block(id);
        List<OreConfiguration.TargetBlockState> targets = new ArrayList<>();
        String value = filler.toLowerCase(Locale.ROOT);
        if (!value.startsWith("#") && value.contains(":")) {
            Block match = block(ResourceIds.parse(value));
            targets.add(OreConfiguration.target(new BlockMatchTest(match), ore.defaultBlockState()));
        } else {
            TagKey<Block> tag = BlockTags.create(ResourceIds.parse(value.startsWith("#") ? value.substring(1) : value));
            targets.add(OreConfiguration.target(new TagMatchTest(tag), ore.defaultBlockState()));
            // Only the normal stone tag requests this pairing. End stone and other custom
            // fillers must never also generate ores in deepslate (#107).
            if (autoDeepslate && tag.equals(BlockTags.STONE_ORE_REPLACEABLES)) {
                ResourceLocation variant = id.withPrefix("deepslate_");
                if (ForgeRegistries.BLOCKS.containsKey(variant)) {
                    Block deep = block(variant);
                    if (deep != Blocks.AIR) {
                        targets.add(OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
                                deep.defaultBlockState()));
                    }
                }
            }
        }
        var config = new OreConfiguration(targets, entry.getMaxVeinSize(), entry.getDiscardChanceOnAirExposure());
        var feature = new ConfiguredFeature<>(Feature.ORE, config);
        return new PlacedFeature(Holder.direct(feature), placement(entry));
    }

    private static PlacementModifier frequency(float rate) {
        // Preserve 3.x's truncation for fractional counts and its reciprocal rarity rule.
        if (rate < 1) return RarityFilter.onAverageOnceEvery((int) (1 / rate));
        int attempts = (int) rate;
        if (attempts <= 256) return CountPlacement.of(attempts);

        // CountPlacement's data codec stops at 256. Both branches of the vanilla threshold
        // modifier return the same count without consuming placement RNG. Keeping one placed
        // feature per filler preserves the seeds of this rule and subsequent rules.
        return NoiseThresholdCountPlacement.of(0.0, attempts, attempts);
    }

    private static List<PlacementModifier> placement(OreEntry entry) {
        List<PlacementModifier> modifiers = new ArrayList<>();
        modifiers.add(frequency(entry.getSpawnRate()));
        modifiers.add(InSquarePlacement.spread());
        VerticalAnchor min = VerticalAnchor.absolute(entry.getMinY());
        VerticalAnchor max = VerticalAnchor.absolute(entry.getMaxY());
        switch (entry.getDistribution()) {
            case TRIANGLE -> modifiers.add(HeightRangePlacement.triangle(min, max));
            case UNIFORM -> modifiers.add(HeightRangePlacement.uniform(min, max));
            case NONE -> { }
        }
        modifiers.add(BiomeFilter.biome());
        return List.copyOf(modifiers);
    }
}
