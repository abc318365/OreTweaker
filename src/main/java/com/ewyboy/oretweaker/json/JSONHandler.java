package com.ewyboy.oretweaker.json;

import com.ewyboy.oretweaker.config.Settings;
import com.ewyboy.oretweaker.json.objects.OreConfig;
import com.ewyboy.oretweaker.json.objects.OreEntry;
import com.ewyboy.oretweaker.json.objects.biome.BiomeFilters;
import com.ewyboy.oretweaker.json.objects.ore.Distribution;
import com.ewyboy.oretweaker.json.template.Templates;
import com.ewyboy.oretweaker.util.ModLogger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public final class JSONHandler {
    // Allow dense 3.x pack rules while catching implausibly large counts before world generation.
    private static final int MAX_SPAWN_RATE = 1024;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void loadComplete() {
        boolean templates = Settings.SETTINGS.regenerateTemplates.get();
        boolean defaults = Settings.SETTINGS.regenerateDefaultSettings.get();
        if (templates) Templates.setup();
        if (defaults) Templates.regenerateDefaultDataFromTemplate();

        // In NeoForge, ConfigValue.set only changes memory. Persist the one-shot
        // switches together so intentionally deleted files stay gone on restart.
        if (templates || defaults) {
            if (templates) Settings.SETTINGS.regenerateTemplates.set(false);
            if (defaults) Settings.SETTINGS.regenerateDefaultSettings.set(false);
            Settings.SPEC.save();
        }
    }

    public static void writeJson(File file, OreConfig config) {
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardOpenOption.CREATE_NEW)) {
            GSON.toJson(config, writer);
        } catch (FileAlreadyExistsException ignored) {
            // Never overwrite an existing pack author's file.
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }

    public record Rule(String source, OreEntry entry, boolean disabled) {}

    /** A new snapshot per pack. Stable file order also fixes replacement feature order across biomes. */
    public static List<Rule> readAllFiles(Path root) {
        return readAllFiles(root, message -> ModLogger.error("%s", message));
    }

    static List<Rule> readAllFiles(Path root, Consumer<String> report) {
        List<Rule> rules = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json")).sorted().forEach(path -> {
                List<Rule> parsed;
                try (Reader reader = Files.newBufferedReader(path)) {
                    parsed = parse(reader, root.relativize(path).toString());
                } catch (IOException | JsonParseException | IllegalArgumentException e) {
                    // This callback also runs on the Create World screen. Throwing here crashes the client.
                    report.accept("Skipping Ore Tweaker file " + path + ": " + e.getMessage());
                    return;
                }
                // A partial file could remove an ore without installing the intended replacement.
                rules.addAll(parsed);
            });
        } catch (IOException | UncheckedIOException e) {
            report.accept("Could not read Ore Tweaker data in " + root + ": " + e.getMessage());
        }
        return List.copyOf(rules);
    }

    static List<Rule> parse(Reader reader, String source) throws IOException {
        JsonReader input = new JsonReader(reader);
        // The default Gson.fromJson reader accepts comments, unquoted keys and other non-JSON syntax.
        JsonElement root = GSON.getAdapter(JsonElement.class).read(input);
        if (input.peek() != JsonToken.END_DOCUMENT || !root.isJsonObject()
                || !root.getAsJsonObject().has("oreConfig") || !root.getAsJsonObject().get("oreConfig").isJsonArray()) {
            throw new IllegalArgumentException("Expected an object containing an oreConfig array");
        }
        checkFilterKeys(root.getAsJsonObject(), true);
        List<Rule> rules = new ArrayList<>();
        for (JsonElement element : root.getAsJsonObject().getAsJsonArray("oreConfig")) {
            String location = source + " oreConfig[" + rules.size() + "]";
            try {
                if (!element.isJsonObject()) throw new IllegalArgumentException("Expected an ore object");
                rules.add(parseRule(element.getAsJsonObject(), location));
            } catch (JsonParseException | IllegalArgumentException e) {
                throw new IllegalArgumentException(location + ": " + e.getMessage(), e);
            }
        }
        return rules;
    }

    private static Rule parseRule(JsonObject object, String source) {
        OreEntry entry = GSON.fromJson(object, OreEntry.class);
        if (entry.getOre() == null || entry.getOre().isBlank()) throw new IllegalArgumentException("Missing ore");
        if (object.has("replace") && (!object.get("replace").isJsonPrimitive()
                || !object.getAsJsonPrimitive("replace").isBoolean())) {
            throw new IllegalArgumentException("replace must be a boolean");
        }

        // The v3 disable templates use -1 for all four numbers. Either endpoint may be Y=-1 (#79).
        boolean disabled = entry.getMinY() == -1 && entry.getMaxY() == -1
                || entry.getMaxVeinSize() == -1 || entry.getSpawnRate() == -1;
        if (disabled) {
            // The original wiki's remove-only example omits replace.
            if (!object.has("replace")) entry.setReplace(true);
            return new Rule(source, entry, true);
        }
        if (object.has("filler") && !object.has("fillers")) {
            throw new IllegalArgumentException("Found 2.x filler. Migrate the whole rule to 3.x, including its biomeFilters");
        }
        checkFilterKeys(object, false);
        if (entry.getFillers() == null || entry.getFillers().isEmpty()
                || entry.getFillers().stream().anyMatch(s -> s == null || s.isBlank())) {
            throw new IllegalArgumentException("Expected a non-empty fillers array");
        }
        if (entry.getDistribution() == null) throw new IllegalArgumentException("Expected UNIFORM, TRIANGLE or NONE");
        if (entry.getDistribution() != Distribution.NONE
                && (!object.has("minY") || !object.has("maxY") || entry.getMinY() > entry.getMaxY())) {
            throw new IllegalArgumentException("Expected minY <= maxY");
        }
        if (entry.getMaxVeinSize() < 1 || entry.getMaxVeinSize() > 64) {
            throw new IllegalArgumentException("maxVeinSize must be 1 to 64");
        }
        if (!(entry.getSpawnRate() > 0 && entry.getSpawnRate() <= MAX_SPAWN_RATE)) {
            throw new IllegalArgumentException("spawnRate must be above 0 and at most " + MAX_SPAWN_RATE);
        }
        if (!(entry.getDiscardChanceOnAirExposure() >= 0 && entry.getDiscardChanceOnAirExposure() <= 1)) {
            throw new IllegalArgumentException("discardChanceOnAirExposure must be 0 to 1");
        }
        if (entry.getBiomeFilter() == null) entry.setBiomeFilter(new BiomeFilters());
        validateSelectors(entry.getBiomeFilter().getBiomeWhitelist());
        validateSelectors(entry.getBiomeFilter().getBiomeBlacklist());
        return new Rule(source, entry, false);
    }

    // Gson otherwise drops these keys. A copied 2.x whitelist could silently become unrestricted.
    private static void checkFilterKeys(JsonObject object, boolean fileRoot) {
        for (String key : object.keySet()) {
            if (!fileRoot && key.equals("biomeFilters")) continue;
            if (key.equalsIgnoreCase("biomeFilters") || key.equalsIgnoreCase("biomeFilter")
                    || key.equalsIgnoreCase("biomeWhitelist") || key.equalsIgnoreCase("biomeBlacklist")) {
                throw new IllegalArgumentException("Misplaced " + key
                        + ". Put biomeWhitelist and biomeBlacklist inside each active ore's biomeFilters object");
            }
        }
        if (!object.has("biomeFilters") || !object.get("biomeFilters").isJsonObject()) return;
        for (String key : object.getAsJsonObject("biomeFilters").keySet()) {
            if (key.equals("biomeWhitelist") || key.equals("biomeBlacklist")) continue;
            if (key.equalsIgnoreCase("biomeWhitelist") || key.equalsIgnoreCase("biomeBlacklist")
                    || key.equalsIgnoreCase("whitelist") || key.equalsIgnoreCase("blacklist")) {
                throw new IllegalArgumentException("Unknown biomeFilters key " + key
                        + ". Use biomeWhitelist or biomeBlacklist");
            }
        }
    }

    private static void validateSelectors(List<String> selectors) {
        if (selectors == null || selectors.stream().anyMatch(s -> s == null || s.isBlank())) {
            throw new IllegalArgumentException("Expected biome IDs, tags or dictionary names");
        }
    }
}
