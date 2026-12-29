package com.ewyboy.oretweaker.tweaking.construction;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class OreInspectionTest {
    @ParameterizedTest
    @CsvSource({"0,1", "1,1", "6,1", "7,2", "12,2", "13,3", "148,25"})
    void everyMissingBiomeAppearsOnce(int missing, int pages) {
        var names = IntStream.range(0, missing).mapToObj(i -> "test:biome_" + i).toList();
        var report = new OreInspection.Coverage(148, names);
        assertEquals(148 - missing, report.covered());
        assertEquals(pages, report.pages());
        var shown = new ArrayList<String>();
        for (int i = 1; i <= pages; i++) {
            var page = report.page(i);
            assertTrue(page.size() <= 6);
            shown.addAll(page);
        }
        assertEquals(names, shown);
        assertThrows(IllegalArgumentException.class, () -> report.page(0));
        assertThrows(IllegalArgumentException.class, () -> report.page(pages + 1));
        assertThrows(IllegalArgumentException.class, () -> report.page(Integer.MAX_VALUE));
    }

    @Test
    void coverageDoesNotRetainMutableLists() {
        var missing = new ArrayList<>(List.of("example:untagged"));
        var report = new OreInspection.Coverage(2, missing);
        missing.clear();
        assertEquals(List.of("example:untagged"), report.page(1));
        assertThrows(UnsupportedOperationException.class, report.missing()::clear);
    }

    @Test
    void localizedFeedbackHasTheExpectedPlaceholders() throws IOException {
        var format = Map.ofEntries(Map.entry("inspect", 3), Map.entry("coverage", 4), Map.entry("missing", 3),
                Map.entry("tags", 2), Map.entry("yes", 0), Map.entry("no", 0), Map.entry("shared", 1),
                Map.entry("more", 1), Map.entry("bad_page", 1), Map.entry("scope", 0), Map.entry("untagged", 0));
        try (var stream = getClass().getResourceAsStream("/assets/oretweaker/lang/zh_cn.json")) {
            assertNotNull(stream);
            var text = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            format.forEach((key, count) -> {
                String value = text.get("commands.oretweaker." + key).getAsString();
                assertFalse(value.isBlank());
                assertEquals(count.intValue(), value.split("%s", -1).length - 1, key);
            });
        }
    }
}
