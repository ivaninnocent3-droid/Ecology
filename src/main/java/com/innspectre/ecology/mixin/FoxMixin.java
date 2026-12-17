package com.innspectre.ecology.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import com.innspectre.ecology.AnimalEcologyGoals;
import com.innspectre.ecology.food.FoodProfiles;
import com.innspectre.ecology.need.NeedManager;
import com.innspectre.ecology.need.NeedType;
import com.innspectre.ecology.predation.HuntTargetGoal;

/**
 * Brings foxes into the simulation:
 * <ul>
 *   <li>shared water/attraction goals, like the other species;</li>
 *   <li>vanilla's always-on chicken/rabbit hunting ({@code landTargetGoal})
 *       is swapped for the hunger-driven HuntTargetGoal. Vanilla still adds
 *       it in setTargetGoals at its usual variant-dependent priority;</li>
 *   <li>eating the food a fox carries (berries, picked-up items) restores
 *       hunger: 5 per point of the food's nutrition.</li>
 * </ul>
 * Fish and baby-turtle hunting stay vanilla.
 */
@Mixin(Fox.class)
public abstract class FoxMixin {

    private static final int HUNGER_PER_NUTRITION = 5;

    @Shadow
    private Goal landTargetGoal;

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void ecology$addEcologyGoals(CallbackInfo ci) {
        Fox fox = (Fox) (Object) this;

        if (FoodProfiles.get(fox.getType()).isEmpty()) {
            return;
        }

        GoalSelector goals = ((MobAccessor) fox).ecology$getGoalSelector();
        AnimalEcologyGoals.addSharedGoals(fox, goals);

        this.landTargetGoal = new HuntTargetGoal(fox);
    }

    @Inject(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private void ecology$onEatCarriedFood(CallbackInfo ci) {
        Fox fox = (Fox) (Object) this;
        ItemStack food = fox.getItemBySlot(EquipmentSlot.MAINHAND);
        FoodProperties properties = food.get(DataComponents.FOOD);

        if (properties != null) {
            NeedManager.change(fox, NeedType.HUNGER,
                    properties.nutrition() * HUNGER_PER_NUTRITION);
        }
    }
}
