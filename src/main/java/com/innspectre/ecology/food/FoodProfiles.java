package com.innspectre.ecology.food;

import java.util.Map;
import java.util.Optional;

import com.innspectre.ecology.Ecology;
import com.innspectre.ecology.data.EcologyCodecs;
import com.innspectre.ecology.data.ProfileTable;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * Species with hunger/thirst. A profile here also switches on the shared
 * food/water goals in the species' mixin (CowMixin covers cow and mooshroom;
 * AbstractHorseMixin covers horse, donkey, mule and llama; FoxMixin foxes).
 *
 * Datapacks: data/&lt;ns&gt;/ecology/food_profiles/*.json
 * ({"entity": ..., "diet": ..., "food_sources": [...]}). Goals are installed
 * when an entity is created, so a species added by JSON only gains them if
 * one of those mixins covers its class.
 */
public final class FoodProfiles {

    public static final ProfileTable<EntityType<?>, FoodProfile> TABLE = new ProfileTable<>(
            "food_profiles",
            Map.ofEntries(
                Map.entry(EntityTypes.SHEEP, FoodProfile.sheep()),
                Map.entry(EntityTypes.COW, FoodProfile.cow()),
                // Mooshrooms also graze mycelium and eat mushrooms
                // (VegetationFoods), so they can live on mushroom islands.
                Map.entry(EntityTypes.MOOSHROOM, FoodProfile.cow()),
                Map.entry(EntityTypes.CHICKEN, FoodProfile.chicken()),
                Map.entry(EntityTypes.PIG, FoodProfile.pig()),
                Map.entry(EntityTypes.WOLF, FoodProfile.wolf()),
                Map.entry(EntityTypes.FOX, FoodProfile.fox()),
                Map.entry(EntityTypes.HORSE, FoodProfile.horse()),
                Map.entry(EntityTypes.DONKEY, FoodProfile.horse()),
                Map.entry(EntityTypes.MULE, FoodProfile.horse()),
                Map.entry(EntityTypes.LLAMA, FoodProfile.horse())
            )
    );

    private FoodProfiles() {
    }

    public static void registerData() {
        TABLE.registerReloader(Ecology.id("food_profiles"), "ecology/food_profiles",
                "entity", EcologyCodecs.ENTITY_TYPE, FoodProfile.MAP_CODEC);
    }

    public static Optional<FoodProfile> get(EntityType<?> type) {
        return TABLE.get(type);
    }
}
