package com.example.parallaxpanorama.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ParallaxConfig {
    public static final ParallaxConfig INSTANCE = new ParallaxConfig();
    public static final double MAX_STRENGTH = 2;

    public boolean enabled;
    public double strength;
    public int xDirection;
    public int yDirection;

    private Path file;
    private Properties saved;

    private ParallaxConfig() {
        reset();
    }

    public void reset() {
        enabled = true;
        strength = 1;
        xDirection = -1;
        yDirection = 1;
    }

    public void load(Path directory) {
        file = directory.resolve("parallaxpanorama.properties");
        reset();
        if (!Files.exists(file)) {
            saved = null;
            save();
            return;
        }

        Properties values = new Properties();
        try (var input = Files.newInputStream(file)) {
            values.load(input);
            enabled = !"false".equalsIgnoreCase(values.getProperty("enabled"));
            xDirection = direction(values.getProperty("x_direction"), xDirection);
            yDirection = direction(values.getProperty("y_direction"), yDirection);
            double value = Double.parseDouble(values.getProperty("strength", "1"));
            if (Double.isFinite(value)) {
                strength = Math.clamp(value, 0, MAX_STRENGTH);
            }
        } catch (IOException | IllegalArgumentException error) {
            warn(error);
        }
        saved = settings();
    }

    private static int direction(String value, int fallback) {
        if ("-1".equals(value)) return -1;
        if ("1".equals(value)) return 1;
        return fallback;
    }

    private Properties settings() {
        Properties values = new Properties();
        values.setProperty("enabled", Boolean.toString(enabled));
        values.setProperty("strength", Double.toString(strength));
        values.setProperty("x_direction", Integer.toString(xDirection));
        values.setProperty("y_direction", Integer.toString(yDirection));
        return values;
    }

    public void save() {
        Properties current = settings();
        if (current.equals(saved)) return;

        try {
            Files.createDirectories(file.getParent());
            try (var output = Files.newOutputStream(file)) {
                current.store(output, "Parallax Panorama");
            }
            saved = current;
        } catch (IOException error) {
            warn(error);
        }
    }

    private static void warn(Exception error) {
        System.getLogger("Parallax Panorama").log(System.Logger.Level.WARNING, error.getMessage(), error);
    }
}
