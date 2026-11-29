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
    private static final int MIN_SPREAD_LIGHT = 9;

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

        /*
         * Ecology grass does NOT die into dirt because of darkness.
         *
         * We cancel the vanilla random tick here so vanilla cannot
         * perform its normal grass -> dirt behaviour.
         */
        if (level.getMaxLocalRawBrightness(pos.above()) < MIN_SPREAD_LIGHT) {
            ci.cancel();
            return;
        }

        // Not every grass tick needs to attempt spreading.
        if (random.nextInt(SPREAD_CHANCE) != 0) {
            ci.cancel();
            return;
        }

        /*
         * Spread patched grass into nearby dirt.
         */
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 3,
                    random.nextInt(3) - 1
            );

            BlockState targetState = level.getBlockState(target);

            if (targetState.is(Blocks.DIRT)
                    && level.getFluidState(target).isEmpty()
                    && level.getMaxLocalRawBrightness(target.above()) >= MIN_SPREAD_LIGHT) {

                level.setBlock(
                        target,
                        ModBlocks.PATCHED_GRASS.defaultBlockState(),
                        3
                );
            }
        }

        // Vanilla grass random-tick behaviour is completely replaced.
        ci.cancel();
    }
}