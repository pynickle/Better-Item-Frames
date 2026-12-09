package com.euphony.better_item_frames.utils;

import com.euphony.better_item_frames.config.BIFConfig;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UtilsTest {
    @Test
    void inflateForRangeUsesVanillaDimensions() {
        AABB base = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        AABB inflated = Utils.inflateForRange(base, BIFConfig.SplashPotionRange.VANILLA);

        assertEquals(new AABB(-4.0, -2.0, -4.0, 5.0, 3.0, 5.0), inflated);
    }

    @Test
    void inflateForRangeUsesHalfDimensions() {
        AABB base = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        AABB inflated = Utils.inflateForRange(base, BIFConfig.SplashPotionRange.HALF);

        assertEquals(new AABB(-2.0, -1.0, -2.0, 3.0, 2.0, 3.0), inflated);
    }

    @Test
    void inflateForRangeDefaultsNullToVanilla() {
        AABB base = new AABB(1.0, 2.0, 3.0, 2.0, 3.0, 4.0);
        AABB inflated = Utils.inflateForRange(base, null);

        assertEquals(base.inflate(4.0, 2.0, 4.0), inflated);
    }
}
