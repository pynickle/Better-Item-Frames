package com.euphony.better_item_frames.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BIFConfigTest {
    private static final String CONFIG_FILE_NAME = "better_item_frames-config.toml";

    @Test
    void createsDefaultConfigWhenMissing(@TempDir Path tempDir) throws IOException {
        BIFConfig config = new BIFConfig(tempDir);

        assertEquals(BIFConfig.SplashPotionRange.VANILLA, config.getSplashPotionRange());
        Path configFile = tempDir.resolve(CONFIG_FILE_NAME);
        assertTrue(Files.exists(configFile));
        String content = Files.readString(configFile);
        assertTrue(content.contains("[gameplay]"));
        assertTrue(content.contains("splash_potion_range = \"vanilla\""));
    }

    @Test
    void readsConfiguredHalfRangeWithoutRewriting(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve(CONFIG_FILE_NAME);
        String original = """
                # Custom user header
                [gameplay]
                # Keep this comment
                splash_potion_range = "half"
                """;
        Files.writeString(configFile, original);

        BIFConfig config = new BIFConfig(tempDir);

        assertEquals(BIFConfig.SplashPotionRange.HALF, config.getSplashPotionRange());
        assertEquals(original, Files.readString(configFile));
    }

    @Test
    void normalizesCaseAndUnquotedValuesWhilePreservingComments(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve(CONFIG_FILE_NAME);
        Files.writeString(configFile, """
                # Keep header
                [gameplay]
                # Keep note
                splash_potion_range = HALF
                """);

        BIFConfig config = new BIFConfig(tempDir);

        assertEquals(BIFConfig.SplashPotionRange.HALF, config.getSplashPotionRange());
        String normalized = Files.readString(configFile);
        assertTrue(normalized.contains("# Keep header"));
        assertTrue(normalized.contains("# Keep note"));
        assertTrue(normalized.contains("splash_potion_range = \"half\""));
    }

    @Test
    void normalizesInvalidValueToVanilla(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve(CONFIG_FILE_NAME);
        Files.writeString(configFile, """
                [gameplay]
                splash_potion_range = "invalid_value"
                """);

        BIFConfig config = new BIFConfig(tempDir);

        assertEquals(BIFConfig.SplashPotionRange.VANILLA, config.getSplashPotionRange());
        assertTrue(Files.readString(configFile).contains("splash_potion_range = \"vanilla\""));
    }

    @Test
    void appendsMissingGameplaySectionWhenAbsent(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve(CONFIG_FILE_NAME);
        Files.writeString(configFile, """
                [other]
                flag = true
                """);

        BIFConfig config = new BIFConfig(tempDir);

        assertEquals(BIFConfig.SplashPotionRange.VANILLA, config.getSplashPotionRange());
        String content = Files.readString(configFile);
        assertTrue(content.contains("[other]"));
        assertTrue(content.contains("flag = true"));
        assertTrue(content.contains("[gameplay]"));
        assertTrue(content.contains("splash_potion_range = \"vanilla\""));
    }

    @Test
    void setSplashPotionRangePersistsAndHandlesNull(@TempDir Path tempDir) throws IOException {
        BIFConfig config = new BIFConfig(tempDir);

        config.setSplashPotionRange(BIFConfig.SplashPotionRange.HALF);
        assertEquals(BIFConfig.SplashPotionRange.HALF, config.getSplashPotionRange());
        assertTrue(Files.readString(tempDir.resolve(CONFIG_FILE_NAME)).contains("splash_potion_range = \"half\""));

        config.setSplashPotionRange(null);
        assertEquals(BIFConfig.SplashPotionRange.VANILLA, config.getSplashPotionRange());
        assertTrue(Files.readString(tempDir.resolve(CONFIG_FILE_NAME)).contains("splash_potion_range = \"vanilla\""));
    }

    @Test
    void splashPotionRangeFromStringHandlesEdgeCases() {
        assertEquals(BIFConfig.SplashPotionRange.VANILLA, BIFConfig.SplashPotionRange.fromString(null));
        assertEquals(BIFConfig.SplashPotionRange.VANILLA, BIFConfig.SplashPotionRange.fromString(""));
        assertEquals(BIFConfig.SplashPotionRange.VANILLA, BIFConfig.SplashPotionRange.fromString("unknown"));
        assertEquals(BIFConfig.SplashPotionRange.HALF, BIFConfig.SplashPotionRange.fromString("  HALF "));
        assertEquals(BIFConfig.SplashPotionRange.VANILLA, BIFConfig.SplashPotionRange.fromString("Vanilla"));
    }
}
