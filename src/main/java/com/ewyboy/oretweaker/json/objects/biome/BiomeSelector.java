package com.ewyboy.oretweaker.json.objects.biome;

import com.ewyboy.oretweaker.util.ResourceIds;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import java.util.Locale;

/** Explicit tags use the current data pack. Bare 3.x dictionary names preserve legacy membership. */
public record BiomeSelector(ResourceLocation id, boolean tag, String dictionary) {
    public static BiomeSelector parse(String name) {
        if (name.startsWith("#")) return new BiomeSelector(ResourceIds.parse(name.substring(1)), true, "");
        if (name.contains(":")) return new BiomeSelector(ResourceIds.parse(name), false, "");

        String legacy = name.toLowerCase(Locale.ROOT);
        String target = switch (legacy) {
            case "overworld", "nether", "end", "forest", "jungle", "savanna", "beach",
                    "ocean", "river", "taiga" -> "minecraft:is_" + legacy;
            case "mesa" -> "minecraft:is_badlands";
            case "hills" -> "minecraft:is_hill";
            // Forge's mountain tag includes both peaks and slopes, as in BiomeDictionary.
            default -> "forge:is_" + legacy;
        };
        return new BiomeSelector(ResourceIds.parse(target), true, legacy);
    }

    public boolean matches(Holder<Biome> biome) {
        boolean member = tag && biome.is(TagKey.create(Registries.BIOME, id));
        return biome.unwrapKey().map(key -> matches(key.location(), member)).orElse(member);
    }

    // Differences between Forge 40.2.2's BiomeDictionary and 47.4.32's built-in tags.
    // Leave modded and newly introduced biomes under the control of their tags.
    boolean matches(ResourceLocation biome, boolean member) {
        if (!tag) return id.equals(biome);
        if (dictionary.isEmpty() || !biome.getNamespace().equals("minecraft")) return member;
        String path = biome.getPath();
        return switch (dictionary) {
            case "beach" -> member || path.equals("stony_shore");
            case "hills" -> member || path.equals("windswept_savanna");
            case "plains" -> !path.equals("snowy_plains") && (member
                    || path.equals("savanna") || path.equals("savanna_plateau"));
            case "sandy", "wet" -> member && !path.equals("beach");
            case "cold", "dry" -> switch (path) {
                case "end_barrens", "end_highlands", "end_midlands", "small_end_islands" -> false;
                default -> member;
            };
            case "forest" -> switch (path) {
                case "crimson_forest", "warped_forest", "windswept_forest", "sparse_jungle",
                        "old_growth_pine_taiga", "old_growth_spruce_taiga", "snowy_taiga", "taiga" -> true;
                default -> member;
            };
            default -> member;
        };
    }

    @Override
    public String toString() {
        if (!dictionary.isEmpty()) return dictionary;
        return tag ? "#" + id : id.toString();
    }
}
