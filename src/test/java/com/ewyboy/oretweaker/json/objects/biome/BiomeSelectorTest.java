package com.ewyboy.oretweaker.json.objects.biome;

import com.ewyboy.oretweaker.util.ResourceIds;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BiomeSelectorTest {
    @ParameterizedTest
    @CsvSource({"OVERWORLD,'#c:is_overworld'", "NETHER,'#c:is_nether'", "end,'#c:is_end'",
            "MOUNTAIN,'#c:is_mountain'", "HILLS,'#c:is_hill'", "MESA,'#c:is_badlands'",
            "HOT,'#c:is_hot'", "CONIFEROUS,'#c:is_tree/coniferous'", "SANDY,'#c:is_sandy'",
            "PEAK,'#c:is_mountain/peak'", "SLOPE,'#c:is_mountain/slope'", "WATER,'#c:is_aquatic'",
            "DENSE,'#c:is_dense_vegetation'", "SPARSE,'#c:is_sparse_vegetation'",
            "minecraft:plains,minecraft:plains", "example:ridge,example:ridge",
            "'#minecraft:is_overworld','#minecraft:is_overworld'", "'#example:my_biomes','#example:my_biomes'",
            "'#forge:is_slope','#forge:is_slope'", "'#c:is_mountain','#c:is_mountain'"})
    void selectorsRoundTripThroughTheDataPack(String input, String expected) {
        var selector = BiomeSelector.parse(input);
        assertEquals(expected, (selector.tag() ? "#" : "") + selector.id());
        assertEquals(selector, BiomeSelector.parse(selector.toString()));
    }

    @ParameterizedTest
    @CsvSource({"BEACH,minecraft:stony_shore,false,true", "HILLS,minecraft:windswept_savanna,false,true",
            "FOREST,minecraft:taiga,false,true", "FOREST,minecraft:warped_forest,false,true",
            "PLAINS,minecraft:savanna,false,true", "PLAINS,minecraft:meadow,false,true",
            "WET,minecraft:beach,true,false", "SANDY,minecraft:beach,true,false",
            "COLD,minecraft:end_midlands,true,false", "DRY,minecraft:small_end_islands,true,false",
            "MOUNTAIN,minecraft:wooded_badlands,false,true", "MOUNTAIN,example:wooded_badlands,false,false",
            "FOREST,example:taiga,false,false", "COLD,example:end_highlands,true,true",
            "SWAMP,minecraft:mangrove_swamp,true,true", "OVERWORLD,minecraft:deep_dark,true,true",
            "OVERWORLD,modded:biome,false,false", "OVERWORLD,modded:biome,true,true"})
    void legacyCorrectionsNeverOverrideExplicitTags(String name, String id, boolean member, boolean legacy) {
        var selector = BiomeSelector.parse(name);
        var biome = ResourceIds.parse(id);
        assertEquals(legacy, BiomeSelector.parse(selector.toString()).matches(biome, member));
        assertEquals(member, BiomeSelector.parse("#" + selector.id()).matches(biome, member));
    }

    @ParameterizedTest
    @ValueSource(strings = {"#", "#mod:", ":forest", "mod:", "minecraft:Bad", "bad biome"})
    void invalidSelectorsHaveAUsefulError(String name) {
        assertThrows(IllegalArgumentException.class, () -> BiomeSelector.parse(name));
    }
}
