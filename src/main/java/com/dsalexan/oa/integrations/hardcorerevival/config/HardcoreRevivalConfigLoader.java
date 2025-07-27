package com.dsalexan.oa.integrations.hardcorerevival.config;

import com.dsalexan.oa.OA;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class HardcoreRevivalConfigLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path CONFIG_FILE = FMLPaths.CONFIGDIR.get().resolve(OA.MOD_ID + "/hardcorerevival/config.json");

    public static void init() {
        try {
            ensureDefaultConfigExists();
            loadConfigFromDisk();
        } catch (Exception e) {
            OA.LOGGER.error("Failed to initialize IdealConfig, using defaults", e);
        }
    }

    /** If the file isn’t already in config/, copy our bundled default into place **/
    private static void ensureDefaultConfigExists() throws IOException {
        if (Files.notExists(CONFIG_FILE)) {
            OA.LOGGER.info("[HardcoreRevivalConfig] hardcorerevival/config.json not found—creating default at {}", CONFIG_FILE);

            // Ensure parent dirs
            Files.createDirectories(CONFIG_FILE.getParent());

            // Copy from bundled resource: /ideal_config/config.json in your JAR
            try (InputStream in = HardcoreRevivalConfigLoader.class.getResourceAsStream("/hardcorerevival/config.json");
                 OutputStream out = Files.newOutputStream(CONFIG_FILE)) {
                if (in == null) {
                    throw new FileNotFoundException("Default config.json resource not found in JAR at /hardcorerevival/config.json");
                }

                in.transferTo(out);
            }
        }
    }

    /** Parse the JSON on disk and set our singleton */
    private static void loadConfigFromDisk() throws IOException {
        try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
            HardcoreRevivalConfig cfg = GSON.fromJson(reader, HardcoreRevivalConfig.class);
            if (cfg == null) throw new IOException("Parsed config was null");
            HardcoreRevivalConfig.set(cfg);
            OA.LOGGER.info("[HardcoreRevivalConfig] Loaded HardcoreRevivalConfig from {}", CONFIG_FILE);
        }
    }
}
