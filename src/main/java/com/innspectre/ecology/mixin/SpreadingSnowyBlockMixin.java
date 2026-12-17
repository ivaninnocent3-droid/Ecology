package com.innspectre.ecology.mixin;

import com.innspectre.ecology.block.ForestFloor;
import com.innspectre.ecology.block.GrassLight;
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

    /** Chance per random tick that shaded grass becomes patched grass. */
    private static final int SHADE_PATCH_CHANCE = 48;
    /** Chance per random tick that dark grass becomes patched (then dirt). */
    private static final int DARK_PATCH_CHANCE = 16;
    /** Chance per random tick of trying to spread onto nearby dirt. */
    private static final int SPREAD_CHANCE = 16;

    /**
     * Replaces vanilla grass's random tick. Light is judged by GrassLight
     * (stored sky/block light, so the time of day changes nothing):
     * <ul>
     *   <li>OPEN grass stays grass, except on a forest floor outside a
     *       clearing, where it slowly turns patched (ForestFloor).</li>
     *   <li>SHADED grass (canopy, overhang, roof) slowly turns patched.</li>
     *   <li>DARK grass (solid block on top, caves) turns patched faster;
     *       PatchedGrassBlock then lets it die back to dirt.</li>
     * </ul>
     * Spreading: open dirt becomes grass, shaded dirt patched grass (forest
     * floors outside clearings: patched too); dark dirt is never colonised.
     */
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
        // Vanilla grass random-tick behaviour is completely replaced.
        ci.cancel();

        GrassLight.Exposure exposure = GrassLight.of(level, pos);
        int patchChance = switch (exposure) {
            case DARK -> DARK_PATCH_CHANCE;
            case SHADED -> SHADE_PATCH_CHANCE;
            case OPEN -> ForestFloor.isForest(level, pos) ? SHADE_PATCH_CHANCE : 0;
        };
        if (patchChance > 0 && random.nextInt(patchChance) == 0
                && (exposure != GrassLight.Exposure.OPEN || !ForestFloor.isClearing(level, pos))) {
            level.setBlock(pos, ModBlocks.PATCHED_GRASS.defaultBlockState(), 3);
            return;
        }

        if (exposure == GrassLight.Exposure.DARK || random.nextInt(SPREAD_CHANCE) != 0) {
            return;
        }

        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 3,
                    random.nextInt(3) - 1
            );

            if (!level.getBlockState(target).is(Blocks.DIRT)
                    || !level.getFluidState(target).isEmpty()
                    || !level.getBlockState(target.above()).isAir()) {
                continue;
            }

            BlockState spread = switch (GrassLight.of(level, target)) {
                case DARK -> null; // no spread into caves or under blocks
                case SHADED -> ModBlocks.PATCHED_GRASS.defaultBlockState();
                case OPEN -> ForestFloor.isForest(level, target) && !ForestFloor.isClearing(level, target)
                        ? ModBlocks.PATCHED_GRASS.defaultBlockState()
                        : Blocks.GRASS_BLOCK.defaultBlockState();
            };
            if (spread != null) {
                level.setBlock(target, spread, 3);
            }
        }
    }
}
