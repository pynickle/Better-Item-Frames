package com.euphony.better_item_frames.neoforge;

import com.euphony.better_item_frames.BetterItemFrames;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(BetterItemFrames.MOD_ID)
public final class BetterItemFramesNeoForge {
    public BetterItemFramesNeoForge() {
        BetterItemFrames.init(FMLPaths.CONFIGDIR.get());
    }
}
