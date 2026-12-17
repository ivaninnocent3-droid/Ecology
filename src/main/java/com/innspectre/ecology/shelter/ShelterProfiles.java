package com.innspectre.ecology.shelter;

import java.util.Map;
import java.util.Optional;

import com.innspectre.ecology.Ecology;
import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.data.ProfileTable;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

public final class ShelterProfiles {

    private static final ShelterProfile DEFAULT =
            new ShelterProfile(12, 5, 3, 4);

    // Wolves are deliberately absent: shelter time is night, when they
    // should remain free to hunt.
    public static final ProfileTable<EntityType<?>, ShelterProfile> TABLE = new ProfileTable<>("shelter_profiles", Map.ofEntries(
            Map.entry(EntityTypes.SHEEP, DEFAULT),
            Map.entry(EntityTypes.COW, DEFAULT),
            Map.entry(EntityTypes.MOOSHROOM, DEFAULT),
            Map.entry(EntityTypes.PIG, DEFAULT),
            Map.entry(EntityTypes.CHICKEN, DEFAULT),
            Map.entry(EntityTypes.HORSE, DEFAULT),
            Map.entry(EntityTypes.DONKEY, DEFAULT),
            Map.entry(EntityTypes.MULE, DEFAULT),
            Map.entry(EntityTypes.LLAMA, DEFAULT)
    ));

    /** Datapacks: data/&lt;ns&gt;/ecology/shelter_profiles/*.json ("entity" + ShelterProfile fields). */
    public static void registerData() {
        TABLE.registerReloader(Ecology.id("shelter_profiles"), "ecology/shelter_profiles",
                "entity", EcologyCodecs.ENTITY_TYPE, ShelterProfile.MAP_CODEC);
    }

    private ShelterProfiles() {
    }

    public static Optional<ShelterProfile> get(EntityType<?> type) {
        return TABLE.get(type);
    }
}