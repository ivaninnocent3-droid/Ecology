package com.innspectre.ecology.block;

import com.innspectre.ecology.Ecology;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Forest floors are patched grass, except in clearings.
 *
 * Forest biomes are the biome tag {@code ecology:forest_floor} (vanilla
 * forests, taigas, jungles and windswept forest; datapacks can add more).
 * Ecohaven generates them as patched grass, and these rules keep them that
 * way at runtime: patched grass there only recovers to grass in a clearing,
 * and grass under the canopy slowly turns into patched grass.
 */
public final class ForestFloor {

    public static final TagKey<Biome> BIOMES =
            TagKey.create(Registries.BIOME, Ecology.id("forest_floor"));

    /** A clearing has no leaves over the column or 8 columns this far away. */
    public static final int CLEARING_RADIUS = 3;

    private ForestFloor() {
    }

    public static boolean isForest(Level level, BlockPos pos) {
        return level.getBiome(pos).is(BIOMES);
    }

    /**
     * Whether pos lies in a clearing: no leaves above it or above 8 columns
     * at CLEARING_RADIUS (leaves = MOTION_BLOCKING above MOTION_BLOCKING_NO_LEAVES).
     * Columns in unloaded chunks count as covered, so this never loads chunks.
     */
    public static boolean isClearing(Level level, BlockPos pos) {
        for (int dx = -CLEARING_RADIUS; dx <= CLEARING_RADIUS; dx += CLEARING_RADIUS) {
            for (int dz = -CLEARING_RADIUS; dz <= CLEARING_RADIUS; dz += CLEARING_RADIUS) {
                int x = pos.getX() + dx;
                int z = pos.getZ() + dz;
                if (!level.hasChunk(x >> 4, z >> 4)) return false;
                int withLeaves = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                int withoutLeaves = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (withLeaves > withoutLeaves && withLeaves > pos.getY()) return false;
            }
        }
        return true;
    }
}
