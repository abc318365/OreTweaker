package com.ewyboy.oretweaker.json;

import com.ewyboy.oretweaker.util.ModLogger;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

public final class InfoHandler {
    public static void setup() {
        try {
            Files.writeString(DirectoryHandler.ORE_TWEAKER_PATH.resolve("Info.txt"), """
                    Ore Tweaker 3 by Ewy / EwyBoy, unofficial NeoForge 1.21.1 port
                    Edit the JSON files in data/. Examples are in templates/.
                    Reopen the world or restart the server to apply edits to new chunks.
                    Existing chunks are left alone. Back up your world before changing world generation.
                    See the README included with this port for syntax and compatibility notes.
                    """, StandardOpenOption.CREATE_NEW);
        } catch (FileAlreadyExistsException ignored) {
            // Keep any existing notes, including those from a previous installation.
        } catch (IOException e) {
            ModLogger.warning("Could not create Ore Tweaker Info.txt: %s", e);
        }
    }
}
