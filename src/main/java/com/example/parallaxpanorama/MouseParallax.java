package com.example.parallaxpanorama;

import com.example.parallaxpanorama.config.ParallaxConfig;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class MouseParallax implements ClientModInitializer {
    private static final double MAX_YAW = 4.8;
    private static final double MAX_PITCH = 2.7;
    private static final double SMOOTHING_SPEED = 7.0;

    private static double yaw;
    private static double pitch;
    private static long lastFrame;

    @Override
    public void onInitializeClient() {
        ParallaxConfig.INSTANCE.load(FabricLoader.getInstance().getConfigDir());
    }

    public static float yawOffset() {
        return (float) yaw;
    }

    public static float pitchOffset() {
        return (float) pitch;
    }

    public static void tick() {
        ParallaxConfig config = ParallaxConfig.INSTANCE;
        if (!config.enabled || config.strength == 0) {
            yaw = pitch = 0;
            lastFrame = 0;
            return;
        }

        long now = System.nanoTime();
        long elapsed = now - lastFrame;
        if (lastFrame == 0 || elapsed > 1_000_000_000L) {
            // Start centered when returning from a world or a long pause.
            lastFrame = now;
            yaw = pitch = 0;
            return;
        }
        lastFrame = now;

        Minecraft client = Minecraft.getInstance();
        Window window = client.getWindow();
        double x = normalize(client.mouseHandler.getScaledXPos(window), window.getGuiScaledWidth());
        double y = normalize(client.mouseHandler.getScaledYPos(window), window.getGuiScaledHeight());
        double seconds = Math.min(elapsed * 1e-9, 0.25);
        double factor = 1 - Math.exp(-SMOOTHING_SPEED * seconds);
        yaw += (x * MAX_YAW * config.strength * config.xDirection - yaw) * factor;
        pitch += (y * MAX_PITCH * config.strength * config.yDirection - pitch) * factor;
    }

    private static double normalize(double position, int size) {
        return size > 0 && Double.isFinite(position) ? Math.clamp(2 * position / size - 1, -1.0, 1.0) : 0;
    }
}
