package com.innspectre.ecology.herd;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * How one species behaves around herds. Distances are in blocks, chances are per check
 * (an animal is checked once every HerdTicker.CHECK_INTERVAL_TICKS ticks).
 *
 * joinRange / maxJoinChance      - how far from a herd's centre an animal can still join it,
 *                                  and the chance when it is right next to the centre
 * formRange / formChance         - when no herd is in range, herdless animals within formRange
 *                                  of each other can start a new herd
 * comfortRadius / comfortPerMember - inside this distance of the centre an animal never leaves;
 *                                  bigger herds spread out, so it grows with herd size
 * leaveRange / maxLeaveChance    - at this distance from the centre the leave chance is at its maximum
 * rejoinCooldownTicks            - how long an animal that left can't rejoin the same herd
 */
public record HerdProfile(
        int maxSize,
        double joinRange,
        double maxJoinChance,
        double formRange,
        double formChance,
        double comfortRadius,
        double comfortPerMember,
        double leaveRange,
        double maxLeaveChance,
        int rejoinCooldownTicks
) {

    /** JSON fields, snake_case (see herd_profiles in the design doc). */
    public static final MapCodec<HerdProfile> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("max_size").forGetter(HerdProfile::maxSize),
            Codec.DOUBLE.fieldOf("join_range").forGetter(HerdProfile::joinRange),
            Codec.DOUBLE.fieldOf("max_join_chance").forGetter(HerdProfile::maxJoinChance),
            Codec.DOUBLE.fieldOf("form_range").forGetter(HerdProfile::formRange),
            Codec.DOUBLE.fieldOf("form_chance").forGetter(HerdProfile::formChance),
            Codec.DOUBLE.fieldOf("comfort_radius").forGetter(HerdProfile::comfortRadius),
            Codec.DOUBLE.fieldOf("comfort_per_member").forGetter(HerdProfile::comfortPerMember),
            Codec.DOUBLE.fieldOf("leave_range").forGetter(HerdProfile::leaveRange),
            Codec.DOUBLE.fieldOf("max_leave_chance").forGetter(HerdProfile::maxLeaveChance),
            Codec.INT.fieldOf("rejoin_cooldown_ticks").forGetter(HerdProfile::rejoinCooldownTicks)
    ).apply(i, HerdProfile::new));

    public HerdProfile {
        if (maxSize < 2) {
            throw new IllegalArgumentException("maxSize must be at least 2");
        }

        if (leaveRange <= comfortRadius) {
            throw new IllegalArgumentException("leaveRange must be greater than comfortRadius");
        }
    }

    /** The comfort radius for a herd of the given size. */
    public double comfortFor(int herdSize) {
        return comfortRadius + comfortPerMember * herdSize;
    }
}