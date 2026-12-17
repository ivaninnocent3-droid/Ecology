
package com.innspectre.ecology.food;

import java.util.List;

import com.innspectre.ecology.data.EcologyCodecs;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FoodProfile(
    DietType diet,
    List<FoodSourceType> foodSources
) {
    /** {"diet": "herbivore", "food_sources": ["vegetation"]} */
    public static final MapCodec<FoodProfile> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            EcologyCodecs.lowerCaseEnum(DietType.class).fieldOf("diet").forGetter(FoodProfile::diet),
            EcologyCodecs.lowerCaseEnum(FoodSourceType.class).listOf().fieldOf("food_sources")
                    .forGetter(FoodProfile::foodSources)
    ).apply(i, FoodProfile::new));

    public FoodProfile {
        foodSources = List.copyOf(foodSources);
    }

    /** Fox: prey and dropped food (berries, items it carries). */
    public static FoodProfile fox() {
        return new FoodProfile(
            DietType.CARNIVORE,
            List.of(FoodSourceType.SMALL_PREY, FoodSourceType.DROPPED_ITEMS)
        );
    }

    public static FoodProfile sheep() {
        return new FoodProfile(
            DietType.HERBIVORE,
            List.of(FoodSourceType.VEGETATION)
        );
    }

    public static FoodProfile cow() {
        return new FoodProfile(
            DietType.HERBIVORE,
            List.of(FoodSourceType.VEGETATION)
        );
    }

    public static FoodProfile chicken() {
        return new FoodProfile(
            DietType.OMNIVORE,
            List.of(
                FoodSourceType.VEGETATION,
                FoodSourceType.SMALL_PREY
            )
        );
    }

    public static FoodProfile pig() {
        return new FoodProfile(
            DietType.OMNIVORE,
            List.of(
                FoodSourceType.VEGETATION,
                FoodSourceType.SMALL_PREY
            )
        );
    }

    public static FoodProfile wolf() {
        return new FoodProfile(
            DietType.CARNIVORE,
            List.of(
                FoodSourceType.DROPPED_ITEMS,
                FoodSourceType.SMALL_PREY,
                FoodSourceType.LARGE_PREY
            )
        );
    }
    public static FoodProfile horse() {
        return new FoodProfile(
            DietType.HERBIVORE,
            List.of(FoodSourceType.VEGETATION)
        );
    }

    public boolean accepts(FoodSourceType source) {
        return foodSources.contains(source);
    }
}
