package com.ewyboy.oretweaker.json.objects.biome;

import com.ewyboy.oretweaker.util.ResourceIds;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BiomeSelectorTest {
    @ParameterizedTest
    @CsvSource({"OVERWORLD,'#minecraft:is_overworld'", "NETHER,'#minecraft:is_nether'", "end,'#minecraft:is_end'",
            "MOUNTAIN,'#forge:is_mountain'", "HILLS,'#minecraft:is_hill'", "MESA,'#minecraft:is_badlands'",
            "HOT,'#forge:is_hot'", "CONIFEROUS,'#forge:is_coniferous'", "SANDY,'#forge:is_sandy'",
            "minecraft:plains,minecraft:plains", "example:ridge,example:ridge",
            "'#minecraft:is_overworld','#minecraft:is_overworld'", "'#example:my_biomes','#example:my_biomes'"})
    void selectorsRoundTripThroughTheDataPack(String input, String expected) {
        var selector = BiomeSelector.parse(input);
        assertEquals(expected, (selector.tag() ? "#" : "") + selector.id());
        assertEquals(selector, BiomeSelector.parse(selector.toString()));
    }

    @ParameterizedTest
    @CsvSource({"BEACH,minecraft:stony_shore,false,true", "HILLS,minecraft:windswept_savanna,false,true",
            "FOREST,minecraft:taiga,false,true", "FOREST,minecraft:warped_forest,false,true",
            "PLAINS,minecraft:savanna,false,true", "PLAINS,minecraft:snowy_plains,true,false",
            "WET,minecraft:beach,true,false", "SANDY,minecraft:beach,true,false",
            "COLD,minecraft:end_midlands,true,false", "DRY,minecraft:small_end_islands,true,false",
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
