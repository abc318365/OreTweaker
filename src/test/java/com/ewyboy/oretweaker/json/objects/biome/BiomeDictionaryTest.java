package com.ewyboy.oretweaker.json.objects.biome;

import com.ewyboy.oretweaker.util.ResourceIds;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Compare every 3.x dictionary name against the actual vanilla and NeoForge test classpath. */
class BiomeDictionaryTest {
    @Test
    void preservesVanillaMembershipAcrossTheLoaderChange() throws IOException {
        try (var input = new BufferedReader(new InputStreamReader(
                getClass().getResourceAsStream("/biome-dictionary.csv"), StandardCharsets.UTF_8))) {
            var rows = input.lines().map(line -> line.split(",", -1)).toList();
            assertEquals(37, rows.size());
            var biomes = new HashSet<String>();
            for (var row : rows) biomes.addAll(paths(row[1]));
            assertEquals(61, biomes.size());
            int matches = 0;
            for (var row : rows) {
                var selector = BiomeSelector.parse(row[0]);
                var expected = paths(row[1]);
                matches += expected.size();
                var members = tagMembers(selector.id(), true);
                for (String path : biomes) {
                    var id = ResourceLocation.withDefaultNamespace(path);
                    boolean member = members.contains(id.toString());
                    assertEquals(expected.contains(path), selector.matches(id, member), row[0] + " / " + id);
                    assertEquals(member, BiomeSelector.parse("#" + selector.id()).matches(id, member));
                }
            }
            assertEquals(235, matches);
        }
    }

    private static Set<String> paths(String value) {
        return value.isEmpty() ? Set.of() : Set.copyOf(Arrays.asList(value.split(" ")));
    }

    // Only the built-in biome tags from the pinned test dependencies are read here.
    private static Set<String> tagMembers(ResourceLocation tag, boolean required) throws IOException {
        String resource = "/data/" + tag.getNamespace() + "/tags/worldgen/biome/" + tag.getPath() + ".json";
        try (var stream = BiomeDictionaryTest.class.getResourceAsStream(resource)) {
            if (!required && stream == null) return Set.of();
            assertNotNull(stream, resource);
            var result = new HashSet<String>();
            var data = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var entry : data.getAsJsonArray("values")) {
                var value = entry.isJsonObject() ? entry.getAsJsonObject() : null;
                String id = value == null ? entry.getAsString() : value.get("id").getAsString();
                boolean mandatory = value == null || !value.has("required") || value.get("required").getAsBoolean();
                if (id.startsWith("#")) result.addAll(tagMembers(ResourceIds.parse(id.substring(1)), mandatory));
                else result.add(id);
            }
            return result;
        }
    }
}
