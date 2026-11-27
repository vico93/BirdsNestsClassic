package panda.birdsnests;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The original server rules and texture preference, including Forge config migration. */
public final class NestConfig {
    private static final Logger LOGGER = LogManager.getLogger("birdsnests");
    private static final Pattern LEGACY_VALUE = Pattern.compile("^\\s*[IBDS]:([A-Z_]+)=(.*?)\\s*$");

    public final int nestRarity;
    public final boolean use32;
    public final boolean allowStacking;
    public final float decayDropModifier;
    public final boolean allowDecayDrops;

    private NestConfig(Properties values) {
        nestRarity = (int) number(values, "NEST_DROP_RARITY", 40, true);
        use32 = bool(values, "USE32_TEXTURE", false);
        allowStacking = bool(values, "ALLOW_STACKING", false);
        decayDropModifier = number(values, "NEST_DECAY_DROP_MULTIPLIER", 1.25F, false);
        allowDecayDrops = bool(values, "ALLOW_DECAY_DROPS", true);
    }

    public static NestConfig load(Path directory) {
        Properties values = new Properties();
        Path config = directory.resolve("birdsnests.properties");
        Path legacy = directory.resolve("birdsnests.cfg");
        boolean create = !Files.exists(config);
        try {
            if (!create) {
                try (Reader reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                    values.load(reader);
                }
            } else if (Files.isRegularFile(legacy)) {
                for (String line : Files.readAllLines(legacy, StandardCharsets.UTF_8)) {
                    Matcher match = LEGACY_VALUE.matcher(line);
                    if (match.matches()) {
                        values.setProperty(match.group(1), match.group(2));
                    }
                }
                LOGGER.info("Migrating Bird's Nests settings from {}", legacy);
            }
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Could not read Bird's Nests configuration; using available values", e);
            create = false;
        }

        NestConfig result = new NestConfig(values);
        if (create) {
            result.save(config);
        }
        return result;
    }

    /** Zero rarity or multiplier disables its drop roll instead of calling nextInt(0). */
    public int decayRarity() {
        return (int) Math.ceil(nestRarity * (double) decayDropModifier);
    }

    private void save(Path config) {
        Properties values = new Properties();
        values.setProperty("NEST_DROP_RARITY", Integer.toString(nestRarity));
        values.setProperty("USE32_TEXTURE", Boolean.toString(use32));
        values.setProperty("ALLOW_STACKING", Boolean.toString(allowStacking));
        values.setProperty("NEST_DECAY_DROP_MULTIPLIER", Float.toString(decayDropModifier));
        values.setProperty("ALLOW_DECAY_DROPS", Boolean.toString(allowDecayDrops));
        Path temporary = null;
        try {
            Files.createDirectories(config.getParent());
            temporary = Files.createTempFile(config.getParent(), "birdsnests-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                values.store(writer, "Bird's Nests: rarity is 1/N; zero disables drops. Changes apply after restart.");
            }
            try {
                Files.move(temporary, config, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, config);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not save Bird's Nests configuration to {}", config, e);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException e) {
                    LOGGER.warn("Could not remove temporary configuration {}", temporary, e);
                }
            }
        }
    }

    private static float number(Properties values, String key, float fallback, boolean integer) {
        String value = values.getProperty(key);
        if (value != null) {
            try {
                float parsed = Float.parseFloat(value);
                if (Float.isNaN(parsed) || Float.isInfinite(parsed) || (integer && parsed != Math.floor(parsed))) {
                    throw new NumberFormatException(value);
                }
                return Math.max(0, Math.min(1000, parsed));
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid {}={}; using {}", key, value, fallback);
            }
        }
        return fallback;
    }

    private static boolean bool(Properties values, String key, boolean fallback) {
        String value = values.getProperty(key);
        if (value != null) {
            if ("true".equalsIgnoreCase(value.trim())) {
                return true;
            }
            if ("false".equalsIgnoreCase(value.trim())) {
                return false;
            }
            LOGGER.warn("Invalid {}={}; using {}", key, value, fallback);
        }
        return fallback;
    }
}
