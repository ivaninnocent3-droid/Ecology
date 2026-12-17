package com.innspectre.ecology.predation;

import java.util.List;
import java.util.Optional;

import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.food.PreyProfiles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.entity.EntityType;

/**
 * How a predator hunts.
 *
 * @param huntBelowHunger only hunts while its hunger is below this (0-100)
 * @param hungerPerKill   hunger restored by a successful kill
 * @param prey            the species it hunts; empty = every PreyProfiles species
 */
public record PredatorProfile(
        int huntBelowHunger,
        int hungerPerKill,
        Optional<List<EntityType<?>>> prey
) {
    public static final MapCodec<PredatorProfile> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("hunt_below_hunger").forGetter(PredatorProfile::huntBelowHunger),
            Codec.INT.fieldOf("hunger_per_kill").forGetter(PredatorProfile::hungerPerKill),
            EcologyCodecs.ENTITY_TYPE.listOf().optionalFieldOf("prey").forGetter(PredatorProfile::prey)
    ).apply(i, PredatorProfile::new));

    public PredatorProfile {
        if (huntBelowHunger < 0 || huntBelowHunger > 100 || hungerPerKill < 0) {
            throw new IllegalArgumentException("Invalid predator profile");
        }
        prey = prey.map(List::copyOf);
    }

    public boolean hunts(EntityType<?> type) {
        return prey.map(list -> list.contains(type)).orElseGet(() -> PreyProfiles.isPrey(type));
    }
}
