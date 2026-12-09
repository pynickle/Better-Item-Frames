package com.euphony.better_item_frames.utils;

import com.euphony.better_item_frames.api.ICustomItemFrame;
import com.euphony.better_item_frames.config.BIFConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class Utils {
    private Utils() {
    }

    public static void handleInvisibility(AbstractThrownPotion thrownPotion, Iterable<MobEffectInstance> effects) {
        for (MobEffectInstance effect : effects) {
            if (effect.is(MobEffects.INVISIBILITY)) {
                setInvisibility(thrownPotion, true);
                return;
            }
        }
    }

    public static void setInvisibility(AbstractThrownPotion thrownPotion, boolean invisibility) {
        AABB checkBox = getBoundingBox(thrownPotion);
        List<ItemFrame> itemFrames = thrownPotion.level().getEntitiesOfClass(ItemFrame.class, checkBox);
        for (ItemFrame frame : itemFrames) {
            ICustomItemFrame itemFrame = (ICustomItemFrame) frame;
            if (invisibility != itemFrame.better_item_frames$getIsInvisible()) {
                itemFrame.better_item_frames$setIsInvisible(invisibility);
            }
        }
    }

    public static AABB inflateForRange(AABB baseBox, BIFConfig.SplashPotionRange range) {
        BIFConfig.SplashPotionRange effectiveRange = range != null ? range : BIFConfig.SplashPotionRange.VANILLA;
        return baseBox.inflate(
                effectiveRange.horizontalInflation(),
                effectiveRange.verticalInflation(),
                effectiveRange.horizontalInflation()
        );
    }

    private static AABB getBoundingBox(AbstractThrownPotion thrownPotion) {
        return inflateForRange(thrownPotion.getBoundingBox(), BIFConfig.getInstance().getSplashPotionRange());
    }
}
