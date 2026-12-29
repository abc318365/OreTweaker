package com.ewyboy.oretweaker.tweaking.construction;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.ScatteredOreFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder;

import java.util.List;
import java.util.Set;

public final class OreDeconstruction {
    private static final List<Decoration> STEPS = List.of(Decoration.UNDERGROUND_ORES, Decoration.UNDERGROUND_DECORATION);

    public static void remove(BiomeGenerationSettingsBuilder generation, Set<ResourceLocation> replacements) {
        if (replacements.isEmpty()) return;
        for (Decoration step : STEPS) {
            generation.getFeatures(step).removeIf(holder -> matches(holder.value(), replacements));
        }
    }

    // Match the target block rather than a hard-coded list of vanilla placement IDs.
    private static boolean matches(PlacedFeature placed, Set<ResourceLocation> replacements) {
        return placed.getFeatures().anyMatch(feature ->
                (feature.feature() instanceof OreFeature || feature.feature() instanceof ScatteredOreFeature)
                    && feature.config() instanceof OreConfiguration ore
                    && ore.targetStates.stream().anyMatch(target ->
                        replacements.contains(BuiltInRegistries.BLOCK.getKey(target.state.getBlock()))));
    }
}
