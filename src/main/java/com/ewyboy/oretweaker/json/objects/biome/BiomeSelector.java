package com.ewyboy.oretweaker.json.objects.biome;

import com.ewyboy.oretweaker.util.ResourceIds;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Explicit tags use the current data pack. Bare 3.x names preserve legacy membership. */
public record BiomeSelector(ResourceLocation id, boolean tag, String dictionary) {
    // Differences between Forge 40.2.2's BiomeDictionary and the built-in 1.21.1 common tags.
    // Only correct the affected vanilla names. New biomes follow the pack's own tags.
    private static final Set<String> OLD_SLOPES = Set.of("savanna_plateau", "wooded_badlands");
    private static final Map<String, Set<String>> INCLUDE = Map.of(
            "beach", Set.of("stony_shore"),
            "forest", Set.of("crimson_forest", "warped_forest", "windswept_forest", "sparse_jungle",
                    "old_growth_pine_taiga", "old_growth_spruce_taiga", "snowy_taiga", "taiga"),
            "hills", Set.of("windswept_savanna"),
            "mountain", OLD_SLOPES,
            "plains", Set.of("meadow", "savanna", "savanna_plateau"),
            "slope", OLD_SLOPES,
            "snowy", Set.of("frozen_ocean", "frozen_river"),
            "sparse", Set.of("dripstone_caves", "eroded_badlands"),
            "wasteland", Set.of("snowy_plains"));
    private static final Map<String, Set<String>> EXCLUDE = Map.of(
            "cold", Set.of("end_barrens", "end_highlands", "end_midlands", "small_end_islands",
                    "old_growth_spruce_taiga", "stony_shore", "windswept_forest", "windswept_gravelly_hills", "windswept_hills"),
            "coniferous", Set.of("old_growth_spruce_taiga"),
            "dense", Set.of("bamboo_jungle"),
            "dry", Set.of("end_barrens", "end_highlands", "end_midlands", "small_end_islands", "savanna", "savanna_plateau"),
            "hot", Set.of("badlands", "mushroom_fields", "wooded_badlands"),
            "sandy", Set.of("beach", "eroded_badlands"),
            "sparse", Set.of("sparse_jungle", "windswept_hills"),
            "wet", Set.of("beach", "dripstone_caves"));

    public static BiomeSelector parse(String name) {
        if (name.startsWith("#")) return new BiomeSelector(ResourceIds.parse(name.substring(1)), true, "");
        if (name.contains(":")) return new BiomeSelector(ResourceIds.parse(name), false, "");

        String legacy = name.toLowerCase(Locale.ROOT);
        String target = switch (legacy) {
            case "mesa" -> "badlands";
            case "hills" -> "hill";
            case "coniferous" -> "tree/coniferous";
            case "dense", "sparse" -> legacy + "_vegetation";
            case "water" -> "aquatic";
            case "peak", "slope" -> "mountain/" + legacy;
            default -> legacy;
        };
        return new BiomeSelector(ResourceIds.parse("c:is_" + target), true, legacy);
    }

    public boolean matches(Holder<Biome> biome) {
        boolean member = tag && biome.is(TagKey.create(Registries.BIOME, id));
        return biome.unwrapKey().map(key -> matches(key.location(), member)).orElse(member);
    }

    boolean matches(ResourceLocation biome, boolean member) {
        if (!tag) return id.equals(biome);
        if (dictionary.isEmpty() || !biome.getNamespace().equals("minecraft")) return member;
        return member ? !EXCLUDE.getOrDefault(dictionary, Set.of()).contains(biome.getPath())
                      : INCLUDE.getOrDefault(dictionary, Set.of()).contains(biome.getPath());
    }

    @Override
    public String toString() {
        if (!dictionary.isEmpty()) return dictionary;
        return tag ? "#" + id : id.toString();
    }
}
