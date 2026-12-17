package com.innspectre.ecology.predation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.innspectre.ecology.Ecology;
import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.data.ProfileTable;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * Hunger-driven hunters. The hunting goal itself is installed by the
 * species mixin (WolfMixin, FoxMixin); this table tunes it.
 *
 * Datapacks: data/&lt;ns&gt;/ecology/predator_profiles/*.json
 * ({"entity": "minecraft:fox", "hunt_below_hunger": 60,
 *   "hunger_per_kill": 25, "prey": ["minecraft:chicken", "minecraft:rabbit"]}).
 */
public final class PredatorProfiles {

    public static final ProfileTable<EntityType<?>, PredatorProfile> TABLE = new ProfileTable<>(
            "predator_profiles",
            Map.of(
                    // Wolves hunt everything in PreyProfiles.
                    EntityTypes.WOLF, new PredatorProfile(60, 30, Optional.empty()),
                    // Foxes keep vanilla's prey: chickens and rabbits.
                    EntityTypes.FOX, new PredatorProfile(60, 25,
                            Optional.of(List.of(EntityTypes.CHICKEN, EntityTypes.RABBIT)))
            )
    );

    private PredatorProfiles() {
    }

    public static void registerData() {
        TABLE.registerReloader(Ecology.id("predator_profiles"), "ecology/predator_profiles",
                "entity", EcologyCodecs.ENTITY_TYPE, PredatorProfile.MAP_CODEC);
    }

    public static Optional<PredatorProfile> get(EntityType<?> type) {
        return TABLE.get(type);
    }
}
