package com.innspectre.ecology.herd;

import java.util.Map;
import java.util.Optional;

import com.innspectre.ecology.Ecology;
import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.data.ProfileTable;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * The species that herd. A species with no entry here is ignored by the herd system.
 * All numbers are placeholders to tune in play.
 */
public final class HerdProfiles {

    /**
     * Herd species. Each also needs a HerdCohesionGoal, which the mixins add:
     * SheepMixin, CowMixin (AbstractCow: cow and mooshroom), PigMixin,
     * ChickenMixin, WolfMixin and AbstractHorseMixin (horse, donkey, mule,
     * llama…). Every herd species also has food and shelter profiles except
     * wolves, which hunt at night instead of sheltering. Camels and goats run on vanilla's Brain AI rather than goals,
     * so they can't herd with this system yet. Trader llamas (bound to their
     * trader) and skeleton/zombie horses are deliberately excluded.
     */
    public static final ProfileTable<EntityType<?>, HerdProfile> TABLE = new ProfileTable<>("herd_profiles", Map.ofEntries(
            Map.entry(EntityTypes.SHEEP, new HerdProfile(
                    50,             // max size
                    24.0, 0.50,     // join range, max join chance
                    12.0, 0.50,     // form range, form chance
                    8.0, 0.25,      // comfort radius, extra comfort per member
                    40.0, 0.01,     // leave range, max leave chance
                    600             // rejoin cooldown
            )),
            Map.entry(EntityTypes.COW, standard(50)),
            Map.entry(EntityTypes.MOOSHROOM, standard(20)),
            Map.entry(EntityTypes.PIG, standard(20)),
            Map.entry(EntityTypes.CHICKEN, standard(20)),
            Map.entry(EntityTypes.WOLF, standard(12)),
            Map.entry(EntityTypes.HORSE, standard(50)),
            Map.entry(EntityTypes.DONKEY, standard(12)),
            Map.entry(EntityTypes.MULE, standard(8)),
            Map.entry(EntityTypes.LLAMA, standard(12))
    ));

    /** Datapacks: data/&lt;ns&gt;/ecology/herd_profiles/*.json ("entity" + HerdProfile fields). */
    public static void registerData() {
        TABLE.registerReloader(Ecology.id("herd_profiles"), "ecology/herd_profiles",
                "entity", EcologyCodecs.ENTITY_TYPE, HerdProfile.MAP_CODEC);
    }

    /** The shared placeholder tuning with a species-specific max size. */
    private static HerdProfile standard(int maxSize) {
        return new HerdProfile(
                maxSize,
                24.0, 0.50,
                12.0, 0.50,
                8.0, 0.25,
                40.0, 0.01,
                600
        );
    }

    private HerdProfiles() {
    }

    public static Optional<HerdProfile> get(EntityType<?> type) {
        return TABLE.get(type);
    }
}