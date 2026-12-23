package ru.rage.core.utils;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public final class ConfigUtil {

    private ConfigUtil() {
    }

    public static YamlConfiguration load(File file) throws IOException {
        if (!file.exists()) {
            Files.createDirectories(file.toPath().getParent());
            Files.createFile(file.toPath());
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    public static void save(YamlConfiguration config, File file) throws IOException {
        Files.createDirectories(file.toPath().getParent());
        config.save(file);
    }

    public static void copyDefault(JavaPlugin plugin, String resourceName, File target) throws IOException {
        if (!target.exists()) {
            Files.createDirectories(target.toPath().getParent());
            try (InputStream in = plugin.getResource(resourceName);
                 java.io.OutputStream out = Files.newOutputStream(target.toPath())) {
                if (in == null) {
                    throw new IOException("Resource not found: " + resourceName);
                }
                in.transferTo(out);
            }
        }
    }
}
