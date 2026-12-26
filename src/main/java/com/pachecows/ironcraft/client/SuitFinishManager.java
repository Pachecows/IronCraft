package com.pachecows.ironcraft.client;

import java.awt.Color;

/**
 * Dynamic Animated 3D Suit Finish Modes (Arc Pulse, Vibranium Pulse, Molten Core, Holographic Chroma)!
 */
public class SuitFinishManager {
    public static final int NORMAL = 0;
    public static final int ARC_PULSE = 1;
    public static final int VIBRANIUM_PULSE = 2;
    public static final int MOLTEN_CORE = 3;
    public static final int HOLO_CHROMA = 4;

    private static int activeFinish = NORMAL;

    public static void setFinish(int mode) {
        activeFinish = Math.floorMod(mode, 5);
    }

    public static int getFinish() { return activeFinish; }

    public static String getFinishName(int mode) {
        return switch (Math.floorMod(mode, 5)) {
            case ARC_PULSE -> "ARC PULSE";
            case VIBRANIUM_PULSE -> "VIBRANIUM PULSE";
            case MOLTEN_CORE -> "MOLTEN CORE";
            case HOLO_CHROMA -> "HOLO CHROMA";
            default -> "STANDARD";
        };
    }

    public static int applyGlow(int baseGlow) {
        if (activeFinish == NORMAL) return baseGlow;
        double t = (System.currentTimeMillis() % 4000L) / 4000.0;
        float pulse = 0.5f + 0.5f * (float) Math.sin(t * Math.PI * 2.0);
        return switch (activeFinish) {
            case ARC_PULSE -> lerpColor(0x0284C7, 0xE0F8FF, pulse);
            case VIBRANIUM_PULSE -> lerpColor(0x581C87, 0xE879F9, pulse);
            case MOLTEN_CORE -> lerpColor(0xDC2626, 0xFDE047, pulse);
            case HOLO_CHROMA -> Color.HSBtoRGB((float) t, 0.85f, 1.0f) & 0xFFFFFF;
            default -> baseGlow;
        };
    }

    private static int lerpColor(int c1, int c2, float f) {
        int r = Math.round(((c1 >> 16) & 0xFF) * (1f - f) + ((c2 >> 16) & 0xFF) * f);
        int g = Math.round(((c1 >> 8) & 0xFF) * (1f - f) + ((c2 >> 8) & 0xFF) * f);
        int b = Math.round((c1 & 0xFF) * (1f - f) + (c2 & 0xFF) * f);
        return (r << 16) | (g << 8) | b;
    }
}
