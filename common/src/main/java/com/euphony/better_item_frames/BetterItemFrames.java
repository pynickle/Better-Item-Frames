package com.euphony.better_item_frames;

import com.euphony.better_item_frames.config.BIFConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class BetterItemFrames {
    public static final String MOD_ID = "better_item_frames";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        init(Path.of("config"));
    }

    public static void init(Path configDir) {
        BIFConfig.init(configDir);
    }
}
