package com.innspectre.ecology.mixin;

import com.innspectre.ecology.block.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpreadingSnowyBlock.class)
public abstract class SpreadingSnowyBlockMixin {

    private static final int SPREAD_CHANCE = 16;
    private static final int MIN_SPREAD_LIGHT = 4;
    private static final int MIN_TARGET_LIGHT = 6;
    private static final int SHADE_SEARCH_RADIUS = 6;
    private static final int SHADE_SAMPLES = 8;

    @Inject(
            method = "randomTick",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ecology$spreadPatchedGrass(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo ci
    ) {
        // Only replace vanilla grass behaviour.
        if ((Object) this != Blocks.GRASS_BLOCK) {
            return;
        }

        // Ecology grass does not decay into dirt. Keep the vanilla tick
        // cancelled even when this source is too dark to spread.
        if (level.getMaxLocalRawBrightness(pos.above()) < MIN_SPREAD_LIGHT) {
            ci.cancel();
            return;
        }

        if (random.nextInt(SPREAD_CHANCE) != 0) {
            ci.cancel();
            return;
        }

        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 3,
                    random.nextInt(3) - 1
            );

            BlockState targetState = level.getBlockState(target);
            if (!targetState.is(Blocks.DIRT)
                    || !level.getFluidState(target).isEmpty()) {
                continue;
            }

            // Avoid underground cave spread while allowing dim woodland shade.
            if (level.getMaxLocalRawBrightness(target.above()) < MIN_TARGET_LIGHT) {
                continue;
            }

            // A shaded target is immediately eligible. Dirt in a small
            // gap can also be colonised when shade exists within six blocks.
            if (!isShadedOrNearShade(level, target, random)) {
                continue;
            }

            level.setBlock(
                    target,
                    ModBlocks.PATCHED_GRASS.defaultBlockState(),
                    3
            );
        }

        // Vanilla grass random-tick behaviour is completely replaced.
        ci.cancel();
    }

    private static boolean isShadedOrNearShade(
            ServerLevel level,
            BlockPos target,
            RandomSource random
    ) {
        if (!level.canSeeSky(target.above())) {
            return true;
        }

        int radiusSquared = SHADE_SEARCH_RADIUS * SHADE_SEARCH_RADIUS;
        for (int sample = 0; sample < SHADE_SAMPLES; sample++) {
            int dx = random.nextInt(SHADE_SEARCH_RADIUS * 2 + 1)
                    - SHADE_SEARCH_RADIUS;
            int dz = random.nextInt(SHADE_SEARCH_RADIUS * 2 + 1)
                    - SHADE_SEARCH_RADIUS;

            if (dx * dx + dz * dz > radiusSquared) {
                continue;
            }

            BlockPos samplePos = target.offset(dx, 0, dz);
            if (level.getMaxLocalRawBrightness(samplePos.above()) >= MIN_TARGET_LIGHT
                    && !level.canSeeSky(samplePos.above())) {
                return true;
            }
        }

        return false;
    }
}