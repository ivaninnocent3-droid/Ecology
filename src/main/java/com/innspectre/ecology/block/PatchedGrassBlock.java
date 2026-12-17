
package com.innspectre.ecology.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gradually recovers into normal grass.
 *
 * Unlike vanilla grass, this block does not spread.
 */
/**
 * Grass that is shaded, grazed or trampled. See GrassLight for how light is
 * judged (stored light, so night time changes nothing).
 *
 * <ul>
 *   <li>OPEN: recovers into grass (1 in 48 per random tick), except on a
 *       forest floor outside a clearing (see ForestFloor).</li>
 *   <li>SHADED: stays patched.</li>
 *   <li>DARK: dies back to dirt (1 in 16).</li>
 * </ul>
 * In any light but dark it spreads onto one nearby dirt block (1 in 16).
 */
public class PatchedGrassBlock extends Block {

    private static final int RECOVERY_CHANCE = 48;
    private static final int DARK_TO_DIRT_CHANCE = 16;
    private static final int SPREAD_CHANCE = 16;

    public PatchedGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random
    ) {
        GrassLight.Exposure exposure = GrassLight.of(level, pos);

        if (exposure == GrassLight.Exposure.DARK) {
            if (random.nextInt(DARK_TO_DIRT_CHANCE) == 0) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 3);
            }
            return;
        }

        // Spread onto nearby dirt that isn't dark (dug or trampled ground
        // regrows, also deep in a forest with no grass left to spread from).
        // Open dirt outside forests then recovers into grass by itself.
        if (random.nextInt(SPREAD_CHANCE) == 0) {
            BlockPos target = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 3,
                    random.nextInt(3) - 1
            );
            if (level.getBlockState(target).is(Blocks.DIRT)
                    && level.getFluidState(target).isEmpty()
                    && level.getBlockState(target.above()).isAir()
                    && GrassLight.of(level, target) != GrassLight.Exposure.DARK) {
                level.setBlock(target, defaultBlockState(), 3);
            }
        }

        if (exposure != GrassLight.Exposure.OPEN) {
            return; // shade keeps it patched
        }

        // Forest floors stay patched except in clearings.
        if (ForestFloor.isForest(level, pos) && !ForestFloor.isClearing(level, pos)) {
            return;
        }

        if (random.nextInt(RECOVERY_CHANCE) == 0) {
            level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        }
    }
}
