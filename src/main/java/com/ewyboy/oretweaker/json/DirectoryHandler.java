package com.ewyboy.oretweaker.json;

import com.ewyboy.oretweaker.OreTweaker;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DirectoryHandler {
    public static final Path ORE_TWEAKER_PATH = FMLPaths.CONFIGDIR.get().resolve(OreTweaker.MOD_ID);
    public static final Path TEMPLATE_PATH = ORE_TWEAKER_PATH.resolve("templates");
    public static final Path BACKUP_PATH = ORE_TWEAKER_PATH.resolve("backup");
    public static final Path DATA_PATH = ORE_TWEAKER_PATH.resolve("data");

    public static void setup() {
        createDirectories(TEMPLATE_PATH);
        createDirectories(BACKUP_PATH);
        createDirectories(DATA_PATH);
    }

    public static void createDirectories(Path directory) {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create Ore Tweaker directory " + directory, e);
        }
    }
}
