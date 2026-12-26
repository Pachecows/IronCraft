package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.network.SelectWeaponPayload;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Spider-Man / Iron Man MCU-style Holographic Rotating Radial Weapon Wheel.
 * Move mouse to pick any installed weapon, then click or release/press R to equip!
 */
public class WeaponWheelScreen extends Screen {
    private final List<SuitWeapon> weapons;
    private final int accentRgb;
    private final long openTimeMs = System.currentTimeMillis();
    private int hoveredIndex;

    public WeaponWheelScreen(SuitData suit, int accentRgb) {
        super(Text.literal("Stark Tactical Weapon Wheel"));
        this.weapons = suit.getWeapons();
        this.accentRgb = accentRgb;
        this.hoveredIndex = weapons.isEmpty() ? 0 : Math.floorMod(suit.activeWeaponIndex(), weapons.size());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Subtle translucent cyan holographic wash instead of dark vanilla blur
        ctx.fill(0, 0, this.width, this.height, 0x33040E1C);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (weapons.isEmpty()) {
            this.close();
            return;
        }

        int cx = this.width / 2;
        int cy = this.height / 2;
        int count = weapons.size();

        // Smooth pop-in scale animation
        float openP = Math.min(1.0f, (System.currentTimeMillis() - openTimeMs) / 140.0f);
        float outerR = 96.0f * (0.72f + 0.28f * openP);
        float innerR = 38.0f * (0.72f + 0.28f * openP);

        // Determine hovered weapon from mouse angle around center
        double dx = mouseX - cx;
        double dy = mouseY - cy;
        if (dx * dx + dy * dy > 16 * 16) {
            double ang = Math.atan2(dy, dx) + Math.PI / 2.0; // 0 = top
            if (ang < 0) ang += Math.PI * 2.0;
            double slice = (Math.PI * 2.0) / count;
            hoveredIndex = (int) Math.floor(((ang + slice * 0.5) % (Math.PI * 2.0)) / slice) % count;
        }

        int accent = 0xFF000000 | accentRgb;
        int accentSoft = 0x66000000 | accentRgb;
        double rot = (System.currentTimeMillis() % 9000L) / 9000.0 * Math.PI * 2.0;

        // Rotating outer & inner Stark holographic rings
        drawRing(ctx, cx, cy, outerR + 8, 48, rot, accentSoft, true);
        drawRing(ctx, cx, cy, outerR, 64, -rot * 0.5, accent, false);
        drawRing(ctx, cx, cy, innerR, 36, rot * 0.8, accent, false);

        // Highlighted wedge arc for the currently hovered weapon
        double slice = (Math.PI * 2.0) / count;
        double midAng = hoveredIndex * slice - Math.PI / 2.0;
        for (int s = -10; s <= 10; s++) {
            double a = midAng + (s / 21.0) * slice * 0.85;
            for (float r = innerR + 4; r <= outerR - 2; r += 3.0f) {
                int px = cx + (int) Math.round(Math.cos(a) * r);
                int py = cy + (int) Math.round(Math.sin(a) * r);
                ctx.fill(px - 1, py - 1, px + 2, py + 2, 0x33000000 | accentRgb);
            }
            int ox = cx + (int) Math.round(Math.cos(a) * (outerR + 2));
            int oy = cy + (int) Math.round(Math.sin(a) * (outerR + 2));
            ctx.fill(ox - 1, oy - 1, ox + 2, oy + 2, 0xFFFDE047);
        }

        // Radial spokes & 3D weapon item nodes around the wheel
        for (int i = 0; i < count; i++) {
            SuitWeapon w = weapons.get(i);
            double spokeA = i * slice - slice * 0.5 - Math.PI / 2.0;
            drawRadialLine(ctx, cx, cy, spokeA, innerR, outerR, accentSoft);

            double nodeA = i * slice - Math.PI / 2.0;
            float iconR = (innerR + outerR) * 0.52f;
            int nx = cx + (int) Math.round(Math.cos(nodeA) * iconR);
            int ny = cy + (int) Math.round(Math.sin(nodeA) * iconR);

            boolean sel = (i == hoveredIndex);
            long cdMs = JarvisHudOverlay.getCooldownRemainingMs(w.ordinal());
            String name = shortLabel(w);
            int tw = this.textRenderer.getWidth(name);

            // Holographic icon socket + actual 3D sculpted weapon item!
            ctx.fill(nx - 10, ny - 13, nx + 10, ny + 7, sel ? 0xCC0A2A42 : 0x88040E1C);
            if (sel) {
                ctx.fill(nx - 10, ny - 13, nx + 10, ny - 12, 0xFFFDE047);
                ctx.fill(nx - 10, ny + 6, nx + 10, ny + 7, 0xFFFDE047);
            }
            var modItem = com.pachecows.ironcraft.registry.ModItems.WEAPON_MODULES.get(w);
            if (modItem != null) {
                ctx.drawItem(new net.minecraft.item.ItemStack(modItem), nx - 8, ny - 11);
            }

            // Crisp label pill below the 3D icon
            int px1 = nx - tw / 2 - 3, py1 = ny + 8;
            int px2 = nx + tw / 2 + 3, py2 = ny + 18;
            ctx.fill(px1, py1, px2, py2, sel ? 0xCC0A2A42 : 0x88040E1C);
            ctx.drawTextWithShadow(this.textRenderer, name, nx - tw / 2, ny + 9, sel ? 0xFFFFFFFF : 0xFFCBD5E1);

            // Live per-weapon cooldown indicator
            if (cdMs > 0) {
                String cds = String.format("%.1fs", cdMs / 1000.0);
                ctx.drawTextWithShadow(this.textRenderer, cds, nx - this.textRenderer.getWidth(cds) / 2, ny - 22, 0xFFF59E0B);
            }
        }

        // Center Holographic Hub readout + large focused 3D weapon preview!
        SuitWeapon focused = weapons.get(hoveredIndex);
        long focusedCd = JarvisHudOverlay.getCooldownRemainingMs(focused.ordinal());
        String hubTitle = shortLabel(focused).toUpperCase();
        String hubCost = focused.getEnergyCost() + " AE";
        String hubCd = focusedCd > 0 ? String.format("%.1fs", focusedCd / 1000.0) : "READY";

        var focusedItem = com.pachecows.ironcraft.registry.ModItems.WEAPON_MODULES.get(focused);
        if (focusedItem != null) {
            ctx.drawItem(new net.minecraft.item.ItemStack(focusedItem), cx - 8, cy - 26);
        }
        ctx.drawTextWithShadow(this.textRenderer, hubTitle, cx - this.textRenderer.getWidth(hubTitle) / 2, cy - 7, 0xFF7DD3FC);
        ctx.drawTextWithShadow(this.textRenderer, hubCost, cx - this.textRenderer.getWidth(hubCost) / 2, cy + 4, 0xFFE2E8F0);
        ctx.drawTextWithShadow(this.textRenderer, hubCd, cx - this.textRenderer.getWidth(hubCd) / 2, cy + 15,
            focusedCd > 0 ? 0xFFF97316 : 0xFF4ADE80);

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void confirmAndClose() {
        if (!weapons.isEmpty()) {
            ClientPlayNetworking.send(new SelectWeaponPayload(hoveredIndex));
        }
        this.close();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        confirmAndClose();
        return true;
    }

    @Override
    public boolean keyReleased(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_R) {
            confirmAndClose();
            return true;
        }
        return super.keyReleased(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static void drawRing(DrawContext ctx, int cx, int cy, float radius, int dots, double rot, int color, boolean segmented) {
        for (int i = 0; i < dots; i++) {
            if (segmented && (i % 6 == 0 || i % 6 == 1)) continue;
            double a = rot + i * (Math.PI * 2.0 / dots);
            int px = cx + (int) Math.round(Math.cos(a) * radius);
            int py = cy + (int) Math.round(Math.sin(a) * radius);
            ctx.fill(px, py, px + 2, py + 2, color);
        }
    }

    private static void drawRadialLine(DrawContext ctx, int cx, int cy, double angle, float r1, float r2, int color) {
        double cos = Math.cos(angle), sin = Math.sin(angle);
        for (float r = r1; r <= r2; r += 3.0f) {
            int px = cx + (int) Math.round(cos * r);
            int py = cy + (int) Math.round(sin * r);
            ctx.fill(px, py, px + 1, py + 1, color);
        }
    }

    private static String shortLabel(SuitWeapon w) {
        return switch (w) {
            case REPULSOR -> "Repulsor";
            case UNIBEAM -> "Unibeam";
            case MICRO_MISSILES -> "Missiles";
            case WRIST_LASER -> "Wrist Laser";
            case ENERGY_BLADE -> "Energy Blade";
            case EMP_PULSE -> "EMP Pulse";
            case CRYO_BEAM -> "Cryo Beam";
            case SONIC_DISRUPTOR -> "Sonic Blast";
            case PLASMA_CANNON -> "Plasma Cannon";
            case SHOULDER_MINIGUN -> "Minigun";
            case TANK_BUSTER -> "Tank-Buster";
            case ORBITAL_STRIKE -> "Orbital Strike";
            case ARC_WHIP_LASH -> "Arc Whips";
            case TEN_RINGS_BEAM -> "Ten Rings";
            case FLAMETHROWER -> "Flamethrower";
            case REPULSOR_SHOTGUN -> "Repulsor Scatter";
            case CLUSTER_BOMB -> "Jericho Cluster";
            case GRAVITY_BEAM -> "Graviton Beam";
            case GAMMA_UNIBEAM -> "Gamma Unibeam";
            case PROTON_CANNON -> "Proton Cannon";
            case MICRO_DARTS -> "Micro-Darts";
            case SONIC_CANNON -> "Sonic Cannon";
            case SHOCK_TASER -> "Arc Taser";
            case ACID_SPRAY -> "Nano-Acid Jet";
            case HOMING_SWARM -> "6-Missile Swarm";
            case THERMAL_LANCE -> "Thermal Lance";
            case VIBRANIUM_WAVE -> "Vibranium Wave";
            case NANO_HAMMER -> "Nano Hammer";
            case NANO_SHIELD_BASH -> "Shield Bash";
            case FREEZE_NOVA -> "Cryo Nova";
            case DARK_MATTER_RAY -> "Dark Matter Ray";
            case PHOTON_CANNON -> "Photon Cannon";
            case EMP_MISSILE -> "EMP Warhead";
            case NANITE_SWARM -> "Hunter Nanites";
            case BIFROST_BEAM -> "Bifrost Beam";
            case ANTIMATTER_NOVA -> "Antimatter Nova";
        };
    }
}
