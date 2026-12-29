package com.ewyboy.oretweaker.json;

import com.ewyboy.oretweaker.json.objects.OreConfig;
import com.ewyboy.oretweaker.json.objects.OreEntry;
import com.ewyboy.oretweaker.json.objects.ore.Distribution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JSONHandlerTest {
    private static final String RULE = """
            {"ore":"minecraft:diamond_ore","fillers":["STONE_ORE_REPLACEABLES"],
             "distribution":"TRIANGLE","minY":-144,"maxY":16,"maxVeinSize":4,
             "spawnRate":0.11111111,"discardChanceOnAirExposure":0.5,
             "biomeFilters":{"biomeWhitelist":["OVERWORLD"],"biomeBlacklist":[]},"replace":true}
            """;

    private static String file(String rule) {
        return "{\"oreConfig\":[" + rule + "]}";
    }

    private static JSONHandler.Rule parse(String rule) throws IOException {
        return JSONHandler.parse(new StringReader(file(rule)), "ores.json").get(0);
    }

    @ParameterizedTest
    @CsvSource({"-1,9,false", "-16,-1,false", "-1,-1,true", "-64,-64,false", "0,0,false"})
    void negativeHeightIsNotADisableFlag(int min, int max, boolean disabled) throws IOException {
        var rule = parse(RULE.replace("16,", max + ",").replace("-144", Integer.toString(min)));
        assertEquals(disabled, rule.disabled());
        assertEquals(min, rule.entry().getMinY());
        assertEquals(max, rule.entry().getMaxY());
    }

    @ParameterizedTest
    @ValueSource(floats = {256, 256.75f, 257, 500, 1024})
    void denseRulesStayInTheFileAlongsideOrdinaryRules(float rate) throws IOException {
        String dense = RULE.replace("0.11111111", Float.toString(rate));
        var rules = JSONHandler.parse(new StringReader(file(RULE + "," + dense)), "dense.json");
        assertEquals(2, rules.size());
        assertEquals(0.11111111f, rules.get(0).entry().getSpawnRate());
        assertEquals(rate, rules.get(1).entry().getSpawnRate());
        assertFalse(rules.get(1).disabled());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "\"biomeWhitelist\":[\"MOUNTAIN\"]",
            "\"biomeBlacklist\":[\"END\"]",
            "\"biomeFilter\":{\"biomeWhitelist\":[\"MOUNTAIN\"]}",
            "\"BiomeFilters\":{\"biomeBlacklist\":[\"END\"]}",
            "\"biomeFilters\":{\"biomeWhiteList\":[\"MOUNTAIN\"]}",
            "\"biomeFilters\":{\"blacklist\":[\"END\"]}"
    })
    void misplacedSelectorsNeverBecomeUnrestrictedPlacements(String filters) {
        String mixed = RULE.replace("\"biomeFilters\":{\"biomeWhitelist\":[\"OVERWORLD\"],\"biomeBlacklist\":[]}", filters);
        var error = assertThrows(IllegalArgumentException.class,
                () -> JSONHandler.parse(new StringReader(file(RULE + "," + mixed)), "mixed.json"));
        assertTrue(error.getMessage().contains("mixed.json oreConfig[1]"));
        assertTrue(error.getMessage().contains("biomeFilters"));
    }

    @Test
    void fileLevelFiltersAreNotSilentlyIgnored() {
        var text = "{\"biomeFilters\":{\"biomeWhitelist\":[\"END\"]},\"oreConfig\":[" + RULE + "]}";
        var error = assertThrows(IllegalArgumentException.class,
                () -> JSONHandler.parse(new StringReader(text), "mixed.json"));
        assertTrue(error.getMessage().contains("Misplaced biomeFilters"));
    }

    @Test
    void keepRemovalTemplatesAndUnrelatedPackMetadata() throws IOException {
        var removal = parse("""
                {"ore":"minecraft:iron_ore","minY":-1,"maxY":-1,"maxVeinSize":-1,"spawnRate":-1,
                 "biomeWhitelist":[],"biomeBlacklist":[]}
                """);
        assertTrue(removal.disabled());
        assertTrue(removal.entry().isReplace());
        var rule = parse(RULE.replace("\"biomeWhitelist\"", "\"_comment\":\"keep\",\"biomeWhitelist\""));
        assertEquals(List.of("OVERWORLD"), rule.entry().getBiomeFilter().getBiomeWhitelist());
    }

    @Test
    void wikiDisableExampleDefaultsToRemoval() throws IOException {
        var rule = parse("""
                {"ore":"minecraft:iron_ore","minY":-1,"maxY":-1,"maxVeinSize":-1,"spawnRate":-1,
                 "biomeFilters":{"biomeWhitelist":[],"biomeBlacklist":[]}}
                """);
        assertTrue(rule.disabled());
        assertTrue(rule.entry().isReplace());
    }

    @Test
    void explicitReplaceFalseDoesNotRemove() throws IOException {
        var rule = parse(RULE.replace("true", "false"));
        assertFalse(rule.disabled());
        assertFalse(rule.entry().isReplace());
        assertEquals(Distribution.TRIANGLE, rule.entry().getDistribution());
        assertEquals(0.11111111f, rule.entry().getSpawnRate());
        assertEquals(0.5f, rule.entry().getDiscardChanceOnAirExposure());
    }

    @ParameterizedTest
    @ValueSource(strings = {"UNIFORM", "TRIANGLE", "NONE"})
    void allLegacyDistributionsAreAccepted(String distribution) throws IOException {
        assertEquals(Distribution.valueOf(distribution),
                parse(RULE.replace("TRIANGLE", distribution)).entry().getDistribution());
    }

    @Test
    void nestedFilesAreReadOnceInStableOrder(@TempDir Path dir) throws IOException {
        Path nested = Files.createDirectories(dir.resolve("a"));
        Files.writeString(dir.resolve("b.json"), file(RULE));
        Files.writeString(nested.resolve("test.json"), file(RULE + "," + RULE));
        Files.writeString(dir.resolve("ignored.bak"), "not json");
        for (int pass = 0; pass < 2; pass++) {
            var rules = JSONHandler.readAllFiles(dir);
            assertEquals(3, rules.size());
            assertTrue(rules.get(0).source().endsWith("test.json oreConfig[0]"));
            assertTrue(rules.get(1).source().endsWith("test.json oreConfig[1]"));
            assertEquals("b.json oreConfig[0]", rules.get(2).source());
        }
    }

    @Test
    void templateRegenerationPreservesExistingEdits(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("edited.json");
        var config = new OreConfig(List.of(new OreEntry("minecraft:iron_ore")));
        JSONHandler.writeJson(file.toFile(), config);
        assertTrue(JSONHandler.readAllFiles(dir).get(0).disabled());
        String custom = file(RULE);
        Files.writeString(file, custom);
        JSONHandler.writeJson(file.toFile(), config);
        assertEquals(custom, Files.readString(file));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{oreConfig:[]}", "{\"oreConfig\":null}", "null", "{}", "[]",
            "{\"oreConfig\":[null]}", "{\"oreConfig\":[]} trailing", "{\"oreConfig\":[{}]}", ""})
    void malformedFilesGiveTheirPath(String text, @TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("broken.json"), text);
        var errors = new ArrayList<String>();
        assertTrue(JSONHandler.readAllFiles(dir, errors::add).isEmpty());
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("broken.json"));
    }

    @Test
    void invalidFileCannotRemoveOresOrBlockOtherFiles(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("bad.json"), file("""
                {"ore":"minecraft:coal_ore","minY":-1,"maxY":-1}, {}
                """));
        Files.writeString(dir.resolve("valid.json"), file(RULE));
        var errors = new ArrayList<String>();
        var rules = JSONHandler.readAllFiles(dir, errors::add);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("bad.json oreConfig[1]"));
        assertEquals(List.of("minecraft:diamond_ore"), rules.stream().map(r -> r.entry().getOre()).toList());
        Files.writeString(dir.resolve("bad.json"), file(RULE));
        assertEquals(2, JSONHandler.readAllFiles(dir, errors::add).size());
        assertEquals(1, errors.size());
    }

    @Test
    void missingDataDirectoryDoesNotBreakWorldCreation(@TempDir Path dir) {
        var errors = new ArrayList<String>();
        assertTrue(JSONHandler.readAllFiles(dir.resolve("missing"), errors::add).isEmpty());
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("missing"));
    }

    @ParameterizedTest
    @CsvSource({"TRIANGLE,UNKNOWN", "0.11111111,0", "0.11111111,1025", "0.5,1.1",
            "-144,99", "STONE_ORE_REPLACEABLES,' '", "true,123"})
    void invalidRulesIdentifyTheirEntry(String from, String to) {
        var error = assertThrows(IllegalArgumentException.class, () -> parse(RULE.replace(from, to)));
        assertTrue(error.getMessage().contains("ores.json oreConfig[0]"));
    }
}
