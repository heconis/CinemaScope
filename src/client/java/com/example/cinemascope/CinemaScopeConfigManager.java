package com.example.cinemascope;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class CinemaScopeConfigManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("CinemaScope");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("cinema_scope.json");

    private static CinemaScopeConfig config = new CinemaScopeConfig();

    private CinemaScopeConfigManager() {
    }

    public static synchronized CinemaScopeConfig get() {
        return config;
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG_PATH)) {
            config = new CinemaScopeConfig();
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            CinemaScopeConfig loaded = GSON.fromJson(reader, CinemaScopeConfig.class);
            if (loaded == null) {
                throw new IllegalStateException("Parsed config is null");
            }
            loaded.sanitize();
            config = loaded;
        } catch (Exception e) {
            backupBrokenConfig();
            LOGGER.warn("Failed to load config. Resetting to defaults.", e);
            config = new CinemaScopeConfig();
            save();
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to save config.", e);
        }
    }

    private static void backupBrokenConfig() {
        try {
            if (!Files.exists(CONFIG_PATH)) {
                return;
            }
            Path backup = CONFIG_PATH.resolveSibling("cinema_scope.json.bak");
            Files.move(CONFIG_PATH, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ex) {
            LOGGER.warn("Failed to back up broken config.", ex);
        }
    }
}
