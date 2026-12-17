package com.innspectre.ecology.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;

/**
 * Light conditions for grass and patched grass, from the STORED sky and
 * block light above the block. Unlike getMaxLocalRawBrightness, these don't
 * depend on the time of day, so open grass never counts as shaded at night.
 *
 * <ul>
 *   <li>OPEN: full skylight (15), i.e. nothing above but transparent blocks
 *       such as plants or glass (a snow layer on the grass is looked past). Leaves dim skylight by 1, so a canopy
 *       already makes a column shaded.</li>
 *   <li>SHADED: no full skylight, but some light (sky or block) of at
 *       least DARK_BELOW: under trees, overhangs, roofs.</li>
 *   <li>DARK: less light than DARK_BELOW: deep caves, or a solid block on top.</li>
 * </ul>
 */
public final class GrassLight {

    public enum Exposure { OPEN, SHADED, DARK }

    /** Below this (stored sky or block) light the ground counts as dark. */
    public static final int DARK_BELOW = 4;

    private GrassLight() {
    }

    public static Exposure of(Level level, BlockPos groundPos) {
        BlockPos above = lightPos(level, groundPos);
        int sky = level.getBrightness(LightLayer.SKY, above);
        if (sky >= 15) return Exposure.OPEN;
        int light = Math.max(sky, level.getBrightness(LightLayer.BLOCK, above));
        return light < DARK_BELOW ? Exposure.DARK : Exposure.SHADED;
    }

    /**
     * Where to read the light: the block above, or above a snow layer
     * lying on the grass (snow counts as weather, not shade; deep layers
     * would otherwise read as dark and kill snowy grass).
     */
    private static BlockPos lightPos(Level level, BlockPos groundPos) {
        BlockPos above = groundPos.above();
        return level.getBlockState(above).is(Blocks.SNOW) ? above.above() : above;
    }

    /** Stored light (max of sky and block) above the block; time-independent. */
    public static int light(Level level, BlockPos groundPos) {
        BlockPos above = lightPos(level, groundPos);
        return Math.max(level.getBrightness(LightLayer.SKY, above), level.getBrightness(LightLayer.BLOCK, above));
    }
}
