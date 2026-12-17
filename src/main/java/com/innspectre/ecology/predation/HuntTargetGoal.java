package com.innspectre.ecology.predation;

import com.innspectre.ecology.PlayerOwned;
import com.innspectre.ecology.need.NeedManager;
import com.innspectre.ecology.need.NeedType;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;

/**
 * Hunger-driven hunting for any species with a PredatorProfile: targets
 * the profile's prey only while hungry. Tamed hunters don't hunt, and
 * player-owned animals are never targeted.
 */
public class HuntTargetGoal extends NearestAttackableTargetGoal<Animal> {

    private final Mob hunter;

    public HuntTargetGoal(Mob hunter) {
        super(
                hunter,
                Animal.class,
                10,
                false,
                false,
                (target, level) -> !PlayerOwned.isOwned(target)
                        && PredatorProfiles.get(hunter.getType())
                                .map(profile -> profile.hunts(target.getType()))
                                .orElse(false)
        );
        this.hunter = hunter;
    }

    @Override
    public boolean canUse() {
        if (PlayerOwned.isOwned(hunter)) {
            return false;
        }

        PredatorProfile profile = PredatorProfiles.get(hunter.getType()).orElse(null);
        if (profile == null
                || NeedManager.get(hunter, NeedType.HUNGER) >= profile.huntBelowHunger()) {
            return false;
        }

        return super.canUse();
    }
}
