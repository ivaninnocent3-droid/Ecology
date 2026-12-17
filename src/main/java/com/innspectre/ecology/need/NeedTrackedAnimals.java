package com.innspectre.ecology.need;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;

/**
 * Loaded animals with tracked hunger/thirst, per level.
 *
 * Filled by NeedEvents on entity load (after the needs have been started)
 * and emptied on unload, so tick handlers such as SurvivalEvents and
 * NaturalBreedingManager walk only these animals instead of every entity
 * in the level. Same pattern as HerdTicker and ShelterManager.
 */
public final class NeedTrackedAnimals {

    private static final Map<ServerLevel, Map<UUID, Animal>> TRACKED = new WeakHashMap<>();

    private NeedTrackedAnimals() {
    }

    static void onLoad(Animal animal, ServerLevel level) {
        if (NeedManager.hasTrackedNeeds(animal)) {
            TRACKED.computeIfAbsent(level, key -> new LinkedHashMap<>())
                    .put(animal.getUUID(), animal);
        }
    }

    static void onUnload(Entity entity, ServerLevel level) {
        Map<UUID, Animal> tracked = TRACKED.get(level);
        if (tracked != null) {
            tracked.remove(entity.getUUID(), entity);
        }
    }

    /** Live view; don't add or remove entities while iterating it. */
    public static Collection<Animal> in(ServerLevel level) {
        Map<UUID, Animal> tracked = TRACKED.get(level);
        return tracked == null ? List.of() : tracked.values();
    }

    /** A copy, safe to iterate while hurting or killing animals. */
    public static List<Animal> snapshot(ServerLevel level) {
        return List.copyOf(in(level));
    }
}
