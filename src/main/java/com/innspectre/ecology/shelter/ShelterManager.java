package com.innspectre.ecology.shelter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import java.util.WeakHashMap;

import com.innspectre.ecology.PlayerOwned;
import com.innspectre.ecology.food.FoodProfiles;
import com.innspectre.ecology.herd.Herd;
import com.innspectre.ecology.herd.HerdManager;
import com.innspectre.ecology.herd.HerdProfiles;
import com.innspectre.ecology.herd.HerdRegistry;
import com.innspectre.ecology.need.NeedManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;

/**
 * Night-time shelter search for herds and lone animals, and the periodic
 * need update that uses each animal's shelter status.
 *
 * Like HerdTicker, it only walks a per-level set of loaded animals it cares
 * about (tracked on entity load/unload), never every entity in the level:
 * animals with a shelter profile, herdable animals (herd members are looked
 * up by UUID) and animals whose hunger/thirst are tracked.
 */
public final class ShelterManager {

    private static final long SEARCH_RETRY_DELAY = 200L;
    private static final long MAX_SEARCH_TIME = 6000L;

    /**
     * Needs decay by elapsed time (NeedManager.advance), so advancing them
     * once a second gives the same totals as every tick at 1/20 of the cost.
     */
    private static final long NEED_UPDATE_INTERVAL = 20L;

    // Runtime-only shelter state for animals that do not belong to a herd.
    private static final Map<UUID, IndividualShelterState> INDIVIDUAL_SHELTERS =
            new LinkedHashMap<>();

    private static final class IndividualShelterState {
        private final long searchStartedAt;
        private long nextSearchTick;
        private ShelterTarget target;

        private IndividualShelterState(long currentTime) {
            this.searchStartedAt = currentTime;
            this.nextSearchTick = currentTime;
        }
    }




    /** Loaded animals this manager cares about, per level, by UUID. */
    private static final Map<ServerLevel, Map<UUID, PathfinderMob>> TRACKED =
            new WeakHashMap<>();

    private ShelterManager() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof PathfinderMob animal && isRelevant(animal)) {
                TRACKED.computeIfAbsent(level, key -> new LinkedHashMap<>())
                        .put(animal.getUUID(), animal);
            }
        });

        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            Map<UUID, PathfinderMob> tracked = TRACKED.get(level);
            if (tracked != null) {
                tracked.remove(entity.getUUID(), entity);
            }
            INDIVIDUAL_SHELTERS.remove(entity.getUUID());
        });

        ServerTickEvents.END_LEVEL_TICK.register(
                ShelterManager::tickLevel
        );
    }

    /**
     * Shelter species, herd species and need-tracked species. The last two
     * checks cover animals whose needs were saved before a profile change.
     */
    private static boolean isRelevant(PathfinderMob animal) {
        return ShelterProfiles.get(animal.getType()).isPresent()
                || HerdProfiles.get(animal.getType()).isPresent()
                || FoodProfiles.get(animal.getType()).isPresent()
                || NeedManager.hasTrackedNeeds(animal);
    }

    public static boolean isShelterTime(ServerLevel level) {
        Holder<WorldClock> overworldClock = level.registryAccess()
                .lookupOrThrow(Registries.WORLD_CLOCK)
                .getOrThrow(WorldClocks.OVERWORLD);

        long time = level.getServer()
                .clockManager()
                .getInstance(overworldClock)
                .totalTicks();

        long timeOfDay = Math.floorMod(time, 24000L);

        return timeOfDay >= 12000L && timeOfDay < 23000L;
    }

    private static void tickLevel(ServerLevel level) {
        long currentTime = level.getGameTime();

        HerdRegistry registry = HerdRegistry.get(level);
        boolean shelterTime = isShelterTime(level);
        boolean updateNeeds = currentTime % NEED_UPDATE_INTERVAL == 0;
        Map<UUID, PathfinderMob> loadedAnimals =
                TRACKED.getOrDefault(level, Map.of());

        // Daytime: nothing to search for. Reset shelter state and, once a
        // second, advance needs.
        if (!shelterTime) {
            INDIVIDUAL_SHELTERS.clear();
            for (Herd herd : registry.herds()) {
                herd.resetShelterState();
            }
            if (updateNeeds) {
                advanceNeeds(level, loadedAnimals);
            }
            return;
        }

        // Process supported animals that aren't currently members of a herd.
        for (PathfinderMob animal : loadedAnimals.values()) {
            if (!animal.isAlive()
                    || HerdManager.getHerd(animal).isPresent()
                    || ShelterProfiles.get(animal.getType()).isEmpty()) {
                continue;
            }

            processIndividualAnimal(level, animal, currentTime);
        }

        for (Herd herd : registry.herds()) {

            // Herds of species that don't shelter (wolves hunt at night;
            // donkeys, llamas, mooshrooms have no shelter profile yet) must
            // not be marked as sheltering: that would switch off herd
            // cohesion and forage exploration all night.
            var profile = ShelterProfiles.get(herd.species());

            if (profile.isEmpty()) {
                herd.resetShelterState();
                continue;
            }

            herd.startShelterSearch(currentTime);

            // A target has already been selected.
            if (herd.shelterTarget().isPresent()) {
                continue;
            }

            // Search period has expired: settle where the herd currently is.
            if (currentTime - herd.shelterSearchStartedAt()
                    >= MAX_SEARCH_TIME) {

                createFallbackTarget(level, herd, loadedAnimals);
                continue;
            }

            if (currentTime < herd.nextShelterSearchTick()) {
                continue;
            }

            var centre = HerdManager.centre(level, herd);

            if (centre.isEmpty()) {
                herd.setNextShelterSearchTick(
                        currentTime + SEARCH_RETRY_DELAY
                );
                continue;
            }

            List<UUID> loadedMemberIds = herd.members().stream()
                    .filter(loadedAnimals::containsKey)
                    .toList();

            if (loadedMemberIds.isEmpty()) {
                herd.setNextShelterSearchTick(
                        currentTime + SEARCH_RETRY_DELAY
                );
                continue;
            }

            var target = ShelterFinder.find(
                    level,
                    centre.get(),
                    profile.get(),
                    loadedMemberIds
            );

            if (target.isPresent()) {
                herd.setShelterTarget(target.get());
            } else {
                herd.setNextShelterSearchTick(
                        currentTime + SEARCH_RETRY_DELAY
                );
            }
        }

        if (updateNeeds) {
            advanceNeeds(level, loadedAnimals);
        }
    }

    /** Advances needs using each animal's actual shelter status. */
    private static void advanceNeeds(
            ServerLevel level,
            Map<UUID, PathfinderMob> loadedAnimals
    ) {
        for (PathfinderMob animal : loadedAnimals.values()) {
            if (animal.isAlive()) {
                NeedManager.advance(animal, isProperlySheltered(level, animal));
            }
        }
    }

    private static void createFallbackTarget(
            ServerLevel level,
            Herd herd,
            Map<UUID, PathfinderMob> loadedAnimals
    ) {
        Map<UUID, BlockPos> assignments = new LinkedHashMap<>();

        BlockPos centre = herd.centre()
                .map(BlockPos::containing)
                .orElseGet(() -> {
                    for (UUID member : herd.members()) {
                        Entity entity = loadedAnimals.get(member);

                        if (entity != null) {
                            return entity.blockPosition();
                        }
                    }

                    return BlockPos.ZERO;
                });

        for (UUID member : herd.members()) {
            Entity entity = loadedAnimals.get(member);

            if (entity != null) {
                // Each loaded animal stays where it currently is.
                assignments.put(member, entity.blockPosition());
            }
        }

        if (assignments.isEmpty()) {
            return;
        }

        herd.setShelterTarget(new ShelterTarget(
                centre,
                assignments,
                false
        ));
    }

    private static boolean isProperlySheltered(
            ServerLevel level,
            Entity entity
    ) {
        if (!(entity instanceof PathfinderMob animal)) {
            return false;
        }

        ShelterTarget target = getShelterTarget(animal).orElse(null);

        if (target == null || !target.roofed()) {
            return false;
        }

        BlockPos assignedPosition = target
                .positionFor(animal.getUUID())
                .orElse(null);

        if (assignedPosition == null) {
            return false;
        }

        // The animal must actually have reached its resting position.
        if (animal.distanceToSqr(
                assignedPosition.getX() + 0.5,
                assignedPosition.getY(),
                assignedPosition.getZ() + 0.5
        ) > 2.25) {
            return false;
        }

        // The roof and resting position must still be valid.
        return ShelterFinder.isValidSpot(level, assignedPosition);
    }

    private static void processIndividualAnimal(
            ServerLevel level,
            PathfinderMob animal,
            long currentTime
    ) {
        UUID animalId = animal.getUUID();

        // Herd members use their herd's shared shelter search instead, and
        // tamed animals stay with their player.
        if (HerdManager.getHerd(animal).isPresent() || PlayerOwned.isOwned(animal)) {
            INDIVIDUAL_SHELTERS.remove(animalId);
            return;
        }

        IndividualShelterState state = INDIVIDUAL_SHELTERS.computeIfAbsent(
                animalId,
                ignored -> new IndividualShelterState(currentTime)
        );

        // Already found a shelter or settled at the fallback position.
        if (state.target != null) {
            return;
        }

        // Give up after five in-game minutes.
        if (currentTime - state.searchStartedAt >= MAX_SEARCH_TIME) {
            BlockPos restingPosition = animal.blockPosition();

            state.target = new ShelterTarget(
                    restingPosition,
                    Map.of(animalId, restingPosition),
                    false
            );

            return;
        }

        // Don't search every tick.
        if (currentTime < state.nextSearchTick) {
            return;
        }

        var profile = ShelterProfiles.get(animal.getType());

        if (profile.isEmpty()) {
            return;
        }

        // Search around this animal rather than a herd centre.
        var target = ShelterFinder.find(
                level,
                animal.position(),
                profile.get(),
                List.of(animalId)
        );

        if (target.isPresent()) {
            state.target = target.get();
        } else {
            state.nextSearchTick = currentTime + SEARCH_RETRY_DELAY;
        }
    }

    public static Optional<ShelterTarget> getShelterTarget(Entity entity) {
        if (!(entity instanceof PathfinderMob animal)) {
            return Optional.empty();
        }

        // Herd members use their shared target.
        Optional<Herd> herd = HerdManager.getHerd(animal);

        if (herd.isPresent()) {
            return herd.get().shelterTarget();
        }

        // Otherwise, look for an individual animal target.
        IndividualShelterState state = INDIVIDUAL_SHELTERS.get(animal.getUUID());

        if (state != null) {
            return Optional.ofNullable(state.target);
        }

        return Optional.empty();
    }

    public static boolean isShelterSearchActive(Entity entity) {
        if (!(entity instanceof PathfinderMob animal)) {
            return false;
        }

        Optional<Herd> herd = HerdManager.getHerd(animal);

        if (herd.isPresent()) {
            return herd.get().isShelterActive();
        }

        return INDIVIDUAL_SHELTERS.containsKey(animal.getUUID());
    }
}