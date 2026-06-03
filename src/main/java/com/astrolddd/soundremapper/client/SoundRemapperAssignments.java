package com.astrolddd.soundremapper.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class SoundRemapperAssignments {
    private static final Map<Identifier, Identifier> ASSIGNMENTS = new LinkedHashMap<>();
    private static boolean loaded;

    private SoundRemapperAssignments() {
    }

    public static Map<Identifier, Identifier> all() {
        ensureLoaded();
        return Collections.unmodifiableMap(ASSIGNMENTS);
    }

    public static Identifier getReplacement(Identifier original) {
        ensureLoaded();
        return ASSIGNMENTS.get(original);
    }

    public static void set(Identifier original, Identifier replacement) {
        ensureLoaded();
        ASSIGNMENTS.put(original, replacement);
        save();
    }

    public static void remove(Identifier original) {
        ensureLoaded();
        ASSIGNMENTS.remove(original);
        save();
    }

    public static void clearAll() {
        ensureLoaded();
        ASSIGNMENTS.clear();
        save();
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }

        loaded = true;
        Path path = configPath();
        if (!Files.exists(path)) {
            return;
        }

        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            properties.load(reader);
        } catch (IOException ignored) {
            return;
        }

        for (String key : properties.stringPropertyNames()) {
            Identifier original = Identifier.tryParse(key);
            Identifier replacement = Identifier.tryParse(properties.getProperty(key));
            if (original != null && replacement != null) {
                ASSIGNMENTS.put(original, replacement);
            }
        }
    }

    private static void save() {
        Properties properties = new Properties();
        for (Map.Entry<Identifier, Identifier> entry : ASSIGNMENTS.entrySet()) {
            properties.setProperty(entry.getKey().toString(), entry.getValue().toString());
        }

        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (var writer = Files.newBufferedWriter(path)) {
                properties.store(writer, "Sound Remapper assignments");
            }
        } catch (IOException ignored) {
        }
    }

    private static Path configPath() {
        return MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config")
                .resolve("sound-remapper.properties");
    }
}
