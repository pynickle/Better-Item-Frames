package com.euphony.better_item_frames.mixin;

import com.euphony.better_item_frames.utils.Utils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractThrownPotion.class)
public class AbstractThrownPotionMixin {
    @Inject(method = "affectEntitiesAround", at = @At("HEAD"))
    private void better_item_frames$applyWater(ServerLevel serverLevel, PotionContents potionContents, CallbackInfo ci) {
        if (potionContents.is(Potions.WATER)) {
            Utils.setInvisibility((AbstractThrownPotion) (Object) this, false);
        }
    }
}
