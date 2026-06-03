package com.astrolddd.soundremapper.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class SoundRemapperCatalog {
    private SoundRemapperCatalog() {
    }

    public static List<SoundItem> sourceSounds() {
        List<Identifier> ids = currentSounds();
        List<SoundItem> sounds = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            sounds.add(new SoundItem("Sound " + (i + 1), ids.get(i)));
        }
        return sounds;
    }

    public static List<SoundItem> currentTargets() {
        List<Identifier> ids = currentSounds();
        List<SoundItem> sounds = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            sounds.add(new SoundItem("csound " + (i + 1), ids.get(i)));
        }
        return sounds;
    }

    public static List<Identifier> currentSounds() {
        List<Identifier> ids = new ArrayList<>();
        Registries.SOUND_EVENT.getIds().forEach(ids::add);
        ids.sort(Comparator.comparing(Identifier::toString));
        return ids;
    }

    public static boolean hasEnabledResourcePackWithSounds() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getResourceManager() == null) {
            return false;
        }

        try {
            if (client.getResourceManager().getAllResources(Identifier.of("minecraft", "sounds.json")).size() > 1) {
                return true;
            }

            Map<Identifier, List<Resource>> soundFiles = client.getResourceManager().findAllResources(
                    "sounds",
                    id -> "minecraft".equals(id.getNamespace()) && id.getPath().endsWith(".ogg")
            );
            return soundFiles.values().stream().anyMatch(resources -> resources.size() > 1);
        } catch (Exception ignored) {
            return false;
        }
    }

    public record SoundItem(String label, Identifier id) {
        public boolean matches(String query) {
            String normalized = query.toLowerCase(Locale.ROOT);
            return label.toLowerCase(Locale.ROOT).contains(normalized)
                    || id.toString().toLowerCase(Locale.ROOT).contains(normalized);
        }
    }
}
