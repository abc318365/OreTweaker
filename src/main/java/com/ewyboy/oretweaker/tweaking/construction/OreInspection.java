package com.ewyboy.oretweaker.tweaking.construction;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** Read the final biome settings. The cache lives only for the duration of one command. */
final class OreInspection {
    private final Set<ResourceLocation> requested;
    private final Map<PlacedFeature, Boolean> matching = new IdentityHashMap<>();

    OreInspection(ResourceLocation block) {
        requested = Set.of(block);
    }

    Stream<Holder<PlacedFeature>> placements(Holder<Biome> biome) {
        var stages = biome.value().getGenerationSettings().features();
        return OreDeconstruction.STEPS.stream()
                .filter(step -> step.ordinal() < stages.size())
                .flatMap(step -> stages.get(step.ordinal()).stream())
                .filter(holder -> matching.computeIfAbsent(holder.value(),
                        feature -> OreDeconstruction.matches(feature, requested)));
    }

    /** A placement can contain more than one ore configuration, even in a single biome. */
    List<String> otherTargets(PlacedFeature placed) {
        return placed.getFeatures().map(feature -> feature.config())
                .filter(OreConfiguration.class::isInstance).map(OreConfiguration.class::cast)
                .flatMap(ore -> ore.targetStates.stream())
                .map(target -> BuiltInRegistries.BLOCK.getKey(target.state.getBlock()))
                .filter(id -> !requested.contains(id))
                .map(ResourceLocation::toString).distinct().sorted().toList();
    }

    static String name(Holder<?> holder) {
        return holder.unwrapKey().map(key -> key.location().toString()).orElse("<inline>");
    }

    Coverage coverage(Collection<Holder<Biome>> biomes) {
        List<String> missing = biomes.stream().filter(biome -> placements(biome).findAny().isEmpty())
                .map(OreInspection::name).sorted().toList();
        return new Coverage(biomes.size(), missing);
    }

    record Coverage(int total, List<String> missing) {
        private static final int PAGE_SIZE = 6;

        Coverage {
            missing = List.copyOf(missing);
        }

        int covered() {
            return total - missing.size();
        }

        int pages() {
            return Math.max(1, Math.ceilDiv(missing.size(), PAGE_SIZE));
        }

        List<String> page(int number) {
            if (number < 1 || number > pages()) throw new IllegalArgumentException("Invalid page");
            int first = (number - 1) * PAGE_SIZE;
            return missing.subList(first, Math.min(missing.size(), first + PAGE_SIZE));
        }
    }
}
