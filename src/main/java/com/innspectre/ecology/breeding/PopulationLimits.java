package com.innspectre.ecology.breeding;

import java.util.Map;

import com.innspectre.ecology.Ecology;
import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.data.ProfileTable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;

/**
 * Local carrying capacity for natural breeding: an animal won't breed on
 * its own while {@code maxNearby} or more animals of its species (adults
 * and young) are within {@code radius} blocks. Player-triggered breeding is
 * not limited. A maxNearby of 0 means the species never breeds naturally.
 *
 * Datapacks: data/&lt;ns&gt;/ecology/population_limits/*.json
 * ({"entity": "minecraft:sheep", "radius": 32, "max_nearby": 24}).
 * Species with tracked needs but no entry use {@link #DEFAULT}.
 */
public final class PopulationLimits {

    public record PopulationLimit(int radius, int maxNearby) {
        public static final MapCodec<PopulationLimit> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.fieldOf("radius").forGetter(PopulationLimit::radius),
                Codec.INT.fieldOf("max_nearby").forGetter(PopulationLimit::maxNearby)
        ).apply(i, PopulationLimit::new));

        public PopulationLimit {
            if (radius < 1 || radius > 128 || maxNearby < 0) {
                throw new IllegalArgumentException("Invalid population limit");
            }
        }
    }

    public static final PopulationLimit DEFAULT = new PopulationLimit(32, 16);

    public static final ProfileTable<EntityType<?>, PopulationLimit> TABLE = new ProfileTable<>(
            "population_limits",
            Map.ofEntries(
                    Map.entry(EntityTypes.SHEEP, new PopulationLimit(32, 24)),
                    Map.entry(EntityTypes.COW, new PopulationLimit(32, 20)),
                    Map.entry(EntityTypes.MOOSHROOM, new PopulationLimit(32, 16)),
                    Map.entry(EntityTypes.PIG, new PopulationLimit(32, 12)),
                    Map.entry(EntityTypes.CHICKEN, new PopulationLimit(24, 16)),
                    Map.entry(EntityTypes.WOLF, new PopulationLimit(48, 8)),
                    Map.entry(EntityTypes.FOX, new PopulationLimit(40, 6)),
                    Map.entry(EntityTypes.HORSE, new PopulationLimit(32, 16)),
                    Map.entry(EntityTypes.DONKEY, new PopulationLimit(32, 10)),
                    Map.entry(EntityTypes.LLAMA, new PopulationLimit(32, 12)),
                    // Mules are sterile.
                    Map.entry(EntityTypes.MULE, new PopulationLimit(32, 0))
            )
    );

    private PopulationLimits() {
    }

    public static void registerData() {
        TABLE.registerReloader(Ecology.id("population_limits"), "ecology/population_limits",
                "entity", EcologyCodecs.ENTITY_TYPE, PopulationLimit.MAP_CODEC);
    }

    public static PopulationLimit limitFor(EntityType<?> type) {
        return TABLE.get(type).orElse(DEFAULT);
    }

    /** True if the area around this animal is at its species' capacity. */
    public static boolean isCrowded(ServerLevel level, Animal animal) {
        PopulationLimit limit = limitFor(animal.getType());
        if (limit.maxNearby() == 0) {
            return true;
        }

        int count = level.getEntitiesOfClass(
                Animal.class,
                animal.getBoundingBox().inflate(limit.radius()),
                other -> other.getType() == animal.getType() && other.isAlive()
        ).size();

        return count >= limit.maxNearby();
    }
}
