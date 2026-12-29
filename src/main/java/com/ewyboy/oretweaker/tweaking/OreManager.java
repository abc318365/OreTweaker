package com.ewyboy.oretweaker.tweaking;

import com.ewyboy.oretweaker.OreTweaker;
import com.ewyboy.oretweaker.json.objects.biome.BiomeSelector;
import com.ewyboy.oretweaker.tweaking.construction.OreDeconstruction;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/** One modifier per worldgen registry. No global feature or biome cache survives a world switch. */
public record OreManager(Set<ResourceLocation> remove, List<Addition> add) implements BiomeModifier {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OreTweaker.MOD_ID);
    private static final Supplier<MapCodec<OreManager>> CODEC = SERIALIZERS.register("tweak_ores", () ->
            RecordCodecBuilder.mapCodec(builder -> builder.group(
                    ResourceLocation.CODEC.listOf().xmap(Set::copyOf, List::copyOf).fieldOf("remove").forGetter(OreManager::remove),
                    Addition.CODEC.listOf().fieldOf("add").forGetter(OreManager::add)
            ).apply(builder, OreManager::new)));

    public record Addition(Holder<PlacedFeature> feature, boolean whitelist, List<BiomeSelector> selectors) {
        private static final Codec<Addition> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                PlacedFeature.CODEC.fieldOf("feature").forGetter(Addition::feature),
                Codec.BOOL.fieldOf("whitelist").forGetter(Addition::whitelist),
                Codec.STRING.xmap(BiomeSelector::parse, BiomeSelector::toString).listOf().fieldOf("selectors")
                        .forGetter(Addition::selectors)
        ).apply(builder, Addition::new));

        boolean appliesTo(Holder<Biome> biome) {
            // A non-empty whitelist takes priority. An empty blacklist accepts every biome.
            return whitelist == selectors.stream().anyMatch(selector -> selector.matches(biome));
        }
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, BiomeInfo.Builder builder) {
        if (phase == Phase.REMOVE) {
            // After other mods' ADD phase, just like the original lowest-priority event.
            OreDeconstruction.remove(builder.getGenerationSettings(), remove);
        } else if (phase == Phase.MODIFY) {
            // Replacements must not remove themselves. Keep the same feature order in all biomes.
            for (Addition addition : add) {
                if (addition.appliesTo(biome)) {
                    builder.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, addition.feature);
                }
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC.get();
    }
}
