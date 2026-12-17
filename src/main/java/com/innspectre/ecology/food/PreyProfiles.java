package com.innspectre.ecology.food;

import java.util.Map;
import java.util.Optional;

import com.innspectre.ecology.Ecology;
import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.data.ProfileTable;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * Species that predators may hunt, with what a kill leaves behind.
 * (Formerly LargePreyProfiles; it always included small animals too.)
 *
 * A predator hunts every species here unless its PredatorProfile lists its
 * own prey. Llamas are deliberately absent: vanilla wolves avoid llamas.
 *
 * Datapacks: data/&lt;ns&gt;/ecology/prey_profiles/*.json
 * ({"entity": "minecraft:goat", "remains": "leather"}).
 */
public final class PreyProfiles {

    public record PreyProfile(PreyRemainsType remains) {
        public static final MapCodec<PreyProfile> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                EcologyCodecs.lowerCaseEnum(PreyRemainsType.class).fieldOf("remains")
                        .forGetter(PreyProfile::remains)
        ).apply(i, PreyProfile::new));
    }

    public static final ProfileTable<EntityType<?>, PreyProfile> TABLE = new ProfileTable<>(
            "prey_profiles",
            Map.ofEntries(
                    Map.entry(EntityTypes.SHEEP, new PreyProfile(PreyRemainsType.WOOL)),
                    Map.entry(EntityTypes.COW, new PreyProfile(PreyRemainsType.LEATHER)),
                    Map.entry(EntityTypes.MOOSHROOM, new PreyProfile(PreyRemainsType.LEATHER)),
                    Map.entry(EntityTypes.CHICKEN, new PreyProfile(PreyRemainsType.FEATHERS)),
                    Map.entry(EntityTypes.PIG, new PreyProfile(PreyRemainsType.NONE)),
                    Map.entry(EntityTypes.HORSE, new PreyProfile(PreyRemainsType.LEATHER)),
                    Map.entry(EntityTypes.DONKEY, new PreyProfile(PreyRemainsType.LEATHER)),
                    Map.entry(EntityTypes.MULE, new PreyProfile(PreyRemainsType.LEATHER)),
                    Map.entry(EntityTypes.RABBIT, new PreyProfile(PreyRemainsType.NONE)),
                    Map.entry(EntityTypes.FOX, new PreyProfile(PreyRemainsType.NONE))
            )
    );

    private PreyProfiles() {
    }

    public static void registerData() {
        TABLE.registerReloader(Ecology.id("prey_profiles"), "ecology/prey_profiles",
                "entity", EcologyCodecs.ENTITY_TYPE, PreyProfile.MAP_CODEC);
    }

    public static Optional<PreyRemainsType> get(EntityType<?> type) {
        return TABLE.get(type).map(PreyProfile::remains);
    }

    public static boolean isPrey(EntityType<?> type) {
        return TABLE.contains(type);
    }
}
