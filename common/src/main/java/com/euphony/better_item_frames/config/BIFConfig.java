package com.euphony.better_item_frames.config;

import com.euphony.better_item_frames.BetterItemFrames;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BIFConfig {
    private static volatile BIFConfig instance;
    private static volatile Path defaultConfigDir = Path.of("config");

    private static final String CONFIG_FILE_NAME = "better_item_frames-config.toml";
    private static final String SPLASH_POTION_RANGE_KEY = "splash_potion_range";
    private static final Pattern SPLASH_POTION_RANGE_ASSIGNMENT_PATTERN =
            Pattern.compile("^\\s*" + SPLASH_POTION_RANGE_KEY + "\\s*=\\s*(.*?)\\s*(?:#.*)?$");
    private static final Pattern SECTION_PATTERN = Pattern.compile("^\\s*\\[([^\\]]+)]\\s*(?:#.*)?$");

    private final Path configDir;
    private Path configPath;
    private SplashPotionRange splashPotionRange = SplashPotionRange.VANILLA;

    public enum SplashPotionRange {
        VANILLA("vanilla", 4.0D, 2.0D),
        HALF("half", 2.0D, 1.0D);

        private final String value;
        private final double horizontalInflation;
        private final double verticalInflation;

        SplashPotionRange(String value, double horizontalInflation, double verticalInflation) {
            this.value = value;
            this.horizontalInflation = horizontalInflation;
            this.verticalInflation = verticalInflation;
        }

        public String getValue() {
            return value;
        }

        public double horizontalInflation() {
            return horizontalInflation;
        }

        public double verticalInflation() {
            return verticalInflation;
        }

        public static SplashPotionRange fromString(String value) {
            if (value == null) {
                return VANILLA;
            }
            String normalized = value.trim().toLowerCase(Locale.ROOT);
            for (SplashPotionRange range : values()) {
                if (range.getValue().equals(normalized)) {
                    return range;
                }
            }
            return VANILLA;
        }
    }

    public BIFConfig(Path configDir) {
        this.configDir = Objects.requireNonNull(configDir, "configDir");
        load();
    }

    public static synchronized void init(Path configDir) {
        defaultConfigDir = Objects.requireNonNull(configDir, "configDir");
        instance = new BIFConfig(defaultConfigDir);
    }

    public static BIFConfig getInstance() {
        BIFConfig current = instance;
        if (current == null) {
            synchronized (BIFConfig.class) {
                current = instance;
                if (current == null) {
                    current = new BIFConfig(defaultConfigDir);
                    instance = current;
                }
            }
        }
        return current;
    }

    private Path getConfigFile() {
        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            BetterItemFrames.LOGGER.error("Failed to create config directory {}", configDir, e);
        }
        return configDir.resolve(CONFIG_FILE_NAME);
    }

    public void load() {
        configPath = getConfigFile();

        if (!Files.exists(configPath)) {
            createDefaultConfig(configPath);
            splashPotionRange = SplashPotionRange.VANILLA;
            return;
        }

        LoadedConfigState loadedConfigState = readConfigState(configPath);
        splashPotionRange = loadedConfigState.splashPotionRange();
        ensureDefaults();
        if (loadedConfigState.requiresNormalization()) {
            save();
        }
    }

    private void createDefaultConfig(Path path) {
        try {
            Files.writeString(path, defaultConfigTemplate(SplashPotionRange.VANILLA));
        } catch (IOException e) {
            BetterItemFrames.LOGGER.error("Failed to create default BetterItemFrames config at {}", path, e);
        }
    }

    private void ensureDefaults() {
        if (splashPotionRange == null) {
            splashPotionRange = SplashPotionRange.VANILLA;
        }
    }

    public SplashPotionRange getSplashPotionRange() {
        return splashPotionRange;
    }

    public void setSplashPotionRange(SplashPotionRange range) {
        splashPotionRange = range != null ? range : SplashPotionRange.VANILLA;
        save();
    }

    public void reload() {
        load();
    }

    public void save() {
        if (configPath == null) {
            configPath = getConfigFile();
        }

        try {
            if (!Files.exists(configPath)) {
                createDefaultConfig(configPath);
            }

            List<String> existingLines = Files.readAllLines(configPath);
            Files.writeString(configPath, buildConfigContent(existingLines));
        } catch (IOException e) {
            BetterItemFrames.LOGGER.error("Failed to save BetterItemFrames config at {}", configPath, e);
        }
    }

    public void close() {
    }

    private LoadedConfigState readConfigState(Path path) {
        try {
            List<String> lines = Files.readAllLines(path);
            boolean inGameplaySection = false;
            boolean hasGameplaySection = false;
            boolean hasSplashPotionRange = false;

            for (String line : lines) {
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                Matcher sectionMatcher = SECTION_PATTERN.matcher(trimmedLine);
                if (sectionMatcher.matches()) {
                    inGameplaySection = "gameplay".equals(sectionMatcher.group(1).trim());
                    hasGameplaySection = hasGameplaySection || inGameplaySection;
                    continue;
                }

                if (!inGameplaySection) {
                    continue;
                }

                Matcher matcher = SPLASH_POTION_RANGE_ASSIGNMENT_PATTERN.matcher(line);
                if (matcher.matches()) {
                    hasSplashPotionRange = true;
                    String rawToken = matcher.group(1).trim();
                    boolean doubleQuoted = rawToken.length() >= 2
                            && rawToken.startsWith("\"")
                            && rawToken.endsWith("\"");
                    String unquoted = stripQuotes(rawToken);
                    SplashPotionRange parsedRange = SplashPotionRange.fromString(unquoted);
                    boolean exactCanonicalValue = doubleQuoted && parsedRange.getValue().equals(unquoted);
                    return new LoadedConfigState(parsedRange, !exactCanonicalValue);
                }
            }

            return new LoadedConfigState(SplashPotionRange.VANILLA, !hasGameplaySection || !hasSplashPotionRange);
        } catch (IOException e) {
            BetterItemFrames.LOGGER.error("Failed to load BetterItemFrames config from {}", path, e);
        }

        return new LoadedConfigState(SplashPotionRange.VANILLA, false);
    }

    private static String stripQuotes(String rawToken) {
        if (rawToken.length() >= 2) {
            char first = rawToken.charAt(0);
            char last = rawToken.charAt(rawToken.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return rawToken.substring(1, rawToken.length() - 1);
            }
        }
        return rawToken;
    }

    private String buildConfigContent(List<String> existingLines) {
        if (existingLines.isEmpty()) {
            return defaultConfigTemplate(splashPotionRange);
        }

        List<String> updatedLines = new ArrayList<>();
        boolean inGameplaySection = false;
        boolean hasGameplaySection = false;
        boolean hasSplashPotionRange = false;

        for (String line : existingLines) {
            String trimmedLine = line.trim();
            Matcher sectionMatcher = SECTION_PATTERN.matcher(trimmedLine);
            boolean isSectionHeader = sectionMatcher.matches();

            if (isSectionHeader) {
                if (inGameplaySection && !hasSplashPotionRange) {
                    updatedLines.add(buildSplashPotionRangeLine());
                    hasSplashPotionRange = true;
                }

                inGameplaySection = "gameplay".equals(sectionMatcher.group(1).trim());
                hasGameplaySection = hasGameplaySection || inGameplaySection;
                updatedLines.add(line);
                continue;
            }

            if (inGameplaySection) {
                Matcher matcher = SPLASH_POTION_RANGE_ASSIGNMENT_PATTERN.matcher(line);
                if (matcher.matches()) {
                    if (!hasSplashPotionRange) {
                        updatedLines.add(buildSplashPotionRangeLine());
                        hasSplashPotionRange = true;
                    }
                    continue;
                }
            }

            updatedLines.add(line);
        }

        if (inGameplaySection && !hasSplashPotionRange) {
            updatedLines.add(buildSplashPotionRangeLine());
        }

        if (!hasGameplaySection) {
            if (!updatedLines.isEmpty() && !updatedLines.get(updatedLines.size() - 1).isBlank()) {
                updatedLines.add("");
            }
            updatedLines.add("[gameplay]");
            updatedLines.add(buildSplashPotionRangeLine());
        }

        return String.join(System.lineSeparator(), updatedLines) + System.lineSeparator();
    }

    private static String defaultConfigTemplate(SplashPotionRange range) {
        return """
                # Better Item Frames Mod Configuration File
                # This file uses TOML format and supports comments

                [gameplay]
                # Splash potion range configuration
                # Controls the range of splash potions when thrown
                # Available options:
                #   "vanilla" - Vanilla range: Use the original Minecraft splash potion range
                #   "half"    - Half range: Reduce the splash potion range to half of vanilla
                # Default value: "vanilla"
                splash_potion_range = "%s"
                """.formatted(range.getValue());
    }

    private String buildSplashPotionRangeLine() {
        return SPLASH_POTION_RANGE_KEY + " = \"" + splashPotionRange.getValue() + "\"";
    }

    private record LoadedConfigState(SplashPotionRange splashPotionRange, boolean requiresNormalization) {
    }
}
