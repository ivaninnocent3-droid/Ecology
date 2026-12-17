package com.innspectre.ecology;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/**
 * Animals a player has tamed: tame wolves (and other TamableAnimals) and
 * tamed horses, donkeys, mules and llamas.
 *
 * They are left out of the wild simulation: no hunger/thirst (so they
 * can't starve in a pen), no night-time shelter search (so they don't
 * wander away from the player's base) and no herd membership (so they
 * don't follow a wild herd off).
 */
public final class PlayerOwned {

    private PlayerOwned() {
    }

    public static boolean isOwned(Entity entity) {
        if (entity instanceof TamableAnimal tamable) {
            return tamable.isTame();
        }
        if (entity instanceof AbstractHorse horse) {
            return horse.isTamed();
        }
        return false;
    }
}
