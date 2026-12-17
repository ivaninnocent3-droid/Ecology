package com.innspectre.ecology.shelter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ShelterProfile(
        int searchRadius,
        int areaRadius,
        int verticalSearchRange,
        int minimumCapacity
) {
    public static final MapCodec<ShelterProfile> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("search_radius").forGetter(ShelterProfile::searchRadius),
            Codec.INT.fieldOf("area_radius").forGetter(ShelterProfile::areaRadius),
            Codec.INT.fieldOf("vertical_search_range").forGetter(ShelterProfile::verticalSearchRange),
            Codec.INT.fieldOf("minimum_capacity").forGetter(ShelterProfile::minimumCapacity)
    ).apply(i, ShelterProfile::new));

    public ShelterProfile {
        if (searchRadius < 1 || areaRadius < 1
                || verticalSearchRange < 0 || minimumCapacity < 1) {
            throw new IllegalArgumentException("Invalid shelter profile");
        }
    }
}