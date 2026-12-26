package com.pachecows.ironcraft.client;

import java.awt.Color;

/**
 * Dynamic Animated 3D Suit Finish Modes + Modular 3D Armor Cosmetics
 * (Arc Reactor Chest Shapes & 3D Back Attachments including Iron Spider Waldoes)!
 */
public class SuitFinishManager {
    public static final int NORMAL = 0;
    public static final int ARC_PULSE = 1;
    public static final int VIBRANIUM_PULSE = 2;
    public static final int MOLTEN_CORE = 3;
    public static final int HOLO_CHROMA = 4;

    public static final int CORE_AUTO = 0;
    public static final int CORE_CIRCLE = 1;
    public static final int CORE_TRIANGLE = 2;
    public static final int CORE_HEXAGON = 3;
    public static final int CORE_HEARTBREAKER = 4;

    public static final int BACK_AERO = 0;
    public static final int BACK_NANO_WINGS = 1;
    public static final int BACK_CANNONS = 2;
    public static final int BACK_WALDOES = 3;

    private static int activeFinish = NORMAL;
    private static int activeCoreShape = CORE_AUTO;
    private static int activeBackAttachment = BACK_AERO;

    public static void setFinish(int mode) { activeFinish = Math.floorMod(mode, 5); }
    public static int getFinish() { return activeFinish; }

    public static void cycleCoreShape() { activeCoreShape = (activeCoreShape + 1) % 5; }
    public static int getCoreShape() { return activeCoreShape; }
    public static String getCoreShapeShort() {
        return switch (activeCoreShape) {
            case CORE_CIRCLE -> "CIR";
            case CORE_TRIANGLE -> "TRI";
            case CORE_HEXAGON -> "HEX";
            case CORE_HEARTBREAKER -> "HRT";
            default -> "AUT";
        };
    }

    public static void cycleBackAttachment() { activeBackAttachment = (activeBackAttachment + 1) % 4; }
    public static int getBackAttachment() { return activeBackAttachment; }
    public static String getBackShort() {
        return switch (activeBackAttachment) {
            case BACK_NANO_WINGS -> "WNG";
            case BACK_CANNONS -> "CAN";
            case BACK_WALDOES -> "WLD";
            default -> "AER";
        };
    }

    public static String getBackDisplayName() {
        return switch (activeBackAttachment) {
            case BACK_NANO_WINGS -> "NANO WINGS";
            case BACK_CANNONS -> "CANNON RACK";
            case BACK_WALDOES -> "IRON SPIDER";
            default -> "AERO FLAPS";
        };
    }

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
