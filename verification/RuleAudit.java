package com.ewyboy.oretweaker.json;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Run with a built mod JAR and the game's Gson on the ordinary class path.
 * Reads only the chosen Ore Tweaker rule directories. No registry or world is loaded.
 */
public final class RuleAudit {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("Pass the Ore Tweaker data directory");
        boolean clean = true;
        for (String arg : args) {
            Path root = Path.of(arg);
            if (!Files.isDirectory(root)) throw new IllegalArgumentException("No such directory: " + root);
            var messages = new ArrayList<String>();
            var entries = JSONHandler.readAllFiles(root, messages::add);
            long disabled = entries.stream().filter(JSONHandler.Rule::disabled).count();
            long large = entries.stream().filter(r -> !r.disabled() && r.entry().getSpawnRate() >= 257).count();
            long files;
            try (var paths = Files.walk(root)) {
                files = paths.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json")).count();
            }
            System.out.printf("%s files=%d parsed=%d disabled=%d high_count=%d messages=%d%n",
                    arg, files, entries.size(), disabled, large, messages.size());
            messages.forEach(System.out::println);
            clean &= messages.isEmpty();
        }
        if (!clean) System.exit(1);
    }
}
