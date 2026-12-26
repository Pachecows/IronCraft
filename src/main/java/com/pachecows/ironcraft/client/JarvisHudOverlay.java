package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Avengers (2012) Mark VII J.A.R.V.I.S. Helmet HUD:
 * - Left vertical TAS / MSL speed & altitude tape
 * - Bottom-left weapon banks (Bank A / Bank B) & cooldown readouts
 * - Center curved semi-circular pitch gauge, heading compass & red/cyan target-lock ring
 * - Right-side radial SUIT DIAGNOSTICS cluster with live wireframe Iron Man suit & FLIGHT MODE panel
 * - Bottom-right 4 circular system status badges (FLT, SHD, CLK, DST)
 */
public class JarvisHudOverlay {
    private static final Map<Integer, long[]> WEAPON_COOLDOWNS = new HashMap<>();
    private static boolean veronicaOnline = false;
    private static double veronicaX = 0, veronicaY = 170, veronicaZ = 0;
    private static String veronicaSuitName = "Mark XLIV (Hulkbuster)";
    private static boolean wasWearingSuit = false;
    private static long bootStartMs = 0L;
    private static int lastLockedEntityId = -1;
    private static float prevYaw = 0f, prevPitch = 0f;
    private static float inertiaX = 0f, inertiaY = 0f;

    public static void updateVeronicaState(boolean launched, double x, double y, double z, String suitName) {
        veronicaOnline = launched;
        veronicaX = x; veronicaY = y; veronicaZ = z;
        veronicaSuitName = suitName;
    }

    public static boolean isVeronicaOnline() { return veronicaOnline; }
    public static Vec3d getVeronicaOrbitPos() { return new Vec3d(veronicaX, veronicaY, veronicaZ); }

    public static void recordCooldown(int weaponOrdinal, int cooldownTicks) {
        long dur = Math.max(50L, cooldownTicks * 50L);
        WEAPON_COOLDOWNS.put(weaponOrdinal, new long[]{System.currentTimeMillis() + dur, dur});
    }

    public static long getCooldownRemainingMs(int weaponOrdinal) {
        long[] entry = WEAPON_COOLDOWNS.get(weaponOrdinal);
        if (entry == null) return 0L;
        return Math.max(0L, entry[0] - System.currentTimeMillis());
    }

    public static float getCooldownProgress(int weaponOrdinal) {
        long[] entry = WEAPON_COOLDOWNS.get(weaponOrdinal);
        if (entry == null || entry[1] <= 0) return 0f;
        long rem = Math.max(0L, entry[0] - System.currentTimeMillis());
        return rem > 0 ? Math.min(1.0f, (float) rem / entry[1]) : 0f;
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;

        // Jade/WTHIT-style Holographic Blueprint Inspector when looking at any multiblock ghost block!
        Attack3DRenderer.GhostHoverInfo ghostHover = Attack3DRenderer.getLookedAtGhostBlock(player);
        if (ghostHover != null) {
            renderGhostBlockJadeTooltip(ctx, client.textRenderer, ghostHover);
        }

        SuitData suit = SuitHelper.getSuitData(player);
        ReactorData reactor = SuitHelper.getReactorData(player);
        boolean wearingEdith = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD).isOf(com.pachecows.ironcraft.registry.ModItems.EDITH_GLASSES);
        if (suit == null) {
            wasWearingSuit = false;
            if (wearingEdith) {
                renderEdithGlassesHud(ctx, client.textRenderer, player, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight());
                return;
            }
            lastLockedEntityId = -1;
            return;
        }
        if (!wasWearingSuit) {
            wasWearingSuit = true;
            bootStartMs = System.currentTimeMillis();
            JarvisVoiceManager.play("online");
        }

        boolean wearingHelmet = SuitHelper.isWearingHelmet(player);
        if (!suit.hasAbility(SuitAbility.JARVIS_HUD) && !wearingHelmet) return;

        TextRenderer tr = client.textRenderer;
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        int accent = suit.customGlowRgb() >= 0 ? suit.getGlowColor()
            : (reactor != null ? reactor.getTier().getGlowColor() : suit.getGlowColor());
        int cyan = 0xFF000000 | accent;
        int cyanSoft = 0x55000000 | accent;
        int alertRed = 0xFFEF4444;
        int alertSoft = 0x88EF4444;

        SuitWeapon active = suit.getActiveWeapon();
        int activeOrd = active != null ? active.ordinal() : -1;
        long cdRemaining = activeOrd >= 0 ? getCooldownRemainingMs(activeOrd) : 0L;
        float cdPct = activeOrd >= 0 ? getCooldownProgress(activeOrd) : 0f;

        if (wearingHelmet) {
            // Smooth MCU helmet visor head-turn inertia
            float dYaw = MathHelper.wrapDegrees(player.getYaw() - prevYaw);
            float dPitch = player.getPitch() - prevPitch;
            prevYaw = player.getYaw();
            prevPitch = player.getPitch();
            inertiaX = MathHelper.clamp(inertiaX * 0.80f - dYaw * 0.45f, -12f, 12f);
            inertiaY = MathHelper.clamp(inertiaY * 0.80f - dPitch * 0.45f, -8f, 8f);

            renderHelmetVisorVignette(ctx, tr, player, suit, sw, sh, cyan, cyanSoft, accent, Math.round(inertiaX), Math.round(inertiaY));

            long bootElapsed = System.currentTimeMillis() - bootStartMs;
            if (bootElapsed < 1700L) {
                renderHelmetBootSequence(ctx, tr, sw, sh, cyan, bootElapsed);
            }
            if (player.getAbilities().flying && (suit.flightMode() == SuitData.FLIGHT_SUPERSONIC || player.isSprinting())) {
                renderMachSpeedlines(ctx, sw, sh, suit.flightMode() == SuitData.FLIGHT_SUPERSONIC ? 0x88E0F2FE : cyanSoft);
            }
            if (suit.shieldEnabled() && suit.hasAbility(SuitAbility.ENERGY_SHIELD)) {
                renderEnergyShieldShimmer(ctx, sw, sh, accent);
            }
            // Battle-Damaged Cracked Visor Glass when helmet durability < 45% or player HP < 35%!
            var helm = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD);
            float helmDmgPct = (helm.getMaxDamage() > 0) ? (float) helm.getDamage() / helm.getMaxDamage() : 0f;
            float hpPct = player.getHealth() / Math.max(1f, player.getMaxHealth());
            if (helmDmgPct >= 0.55f || hpPct <= 0.35f) {
                renderCrackedVisorOverlay(ctx, tr, sw, sh, Math.max(helmDmgPct, 1.0f - hpPct));
            }
            renderLeftAltitudeSpeedTape(ctx, tr, player, sh, cyan, cyanSoft, alertRed, alertSoft);
            renderCenterCurvedPitchAndTarget(ctx, tr, player, sw, sh, cyan, cyanSoft, alertRed, alertSoft, cdRemaining, cdPct);
        }

        renderRightSuitDiagnosticsCluster(ctx, tr, player, suit, reactor, sw, sh, cyan, cyanSoft, alertRed);
        renderBottomLeftWeaponBanks(ctx, tr, suit, sh, cyan, cyanSoft, alertRed);
        renderBottomRightCircularBadges(ctx, tr, suit, sw, sh, cyan, alertRed);
    }

    // --- E.D.I.T.H. TACTICAL AR GLASSES HUD (When worn in Helmet slot without an Iron Man suit) ---
    private static void renderEdithGlassesHud(DrawContext ctx, TextRenderer tr, PlayerEntity player, int sw, int sh) {
        int cyan = 0xFF38BDF8;
        int cyanSoft = 0x6638BDF8;
        // Subtle blue-tinted AR lens edge framing
        ctx.fill(0, 0, sw, 2, 0x4438BDF8);
        ctx.fill(0, sh - 2, sw, sh, 0x4438BDF8);
        String tag = "E.D.I.T.H. TACTICAL AR · ONLINE";
        int tw = tr.getWidth(tag);
        ctx.fill(sw / 2 - tw / 2 - 8, 5, sw / 2 + tw / 2 + 8, 17, 0x77041222);
        ctx.fill(sw / 2 - tw / 2 - 8, 5, sw / 2 + tw / 2 + 8, 6, cyan);
        ctx.drawTextWithShadow(tr, tag, sw / 2 - tw / 2, 7, 0xFF7DD3FC);
        renderCenterCurvedPitchAndTarget(ctx, tr, player, sw, sh, cyan, cyanSoft, 0xFFEF4444, 0x88EF4444, 0L, 0f);
    }

    // --- 0. CURVED MCU HELMET VISOR VIGNETTE + HEAD-TURN INERTIA + ORBIT TELEMETRY ---
    private static void renderHelmetVisorVignette(DrawContext ctx, TextRenderer tr, PlayerEntity player, SuitData suit,
                                                  int sw, int sh, int cyan, int cyanSoft, int accent, int ox, int oy) {
        int edgeTint = 0x1A000000 | accent;
        int deepEdge = 0x33040D1A;
        // Subtle curved top & bottom visor framing bars
        ctx.fill(0, 0, sw, 3, deepEdge);
        ctx.fill(0, sh - 3, sw, sh, deepEdge);
        ctx.fill(0, 3, sw, 6, edgeTint);
        ctx.fill(0, sh - 6, sw, sh - 3, edgeTint);

        // Inertial holographic corner visor brackets (gently sway with head rotation!)
        int m = 10;
        int lx = m + ox, rx = sw - m + ox, ty = m + oy, by = sh - m + oy;
        // Top-Left
        ctx.fill(lx, ty, lx + 26, ty + 1, cyanSoft);
        ctx.fill(lx, ty, lx + 1, ty + 18, cyanSoft);
        // Top-Right
        ctx.fill(rx - 26, ty, rx, ty + 1, cyanSoft);
        ctx.fill(rx - 1, ty, rx, ty + 18, cyanSoft);
        // Bottom-Left
        ctx.fill(lx, by - 1, lx + 26, by, cyanSoft);
        ctx.fill(lx, by - 18, lx + 1, by, cyanSoft);
        // Bottom-Right
        ctx.fill(rx - 26, by - 1, rx, by, cyanSoft);
        ctx.fill(rx - 1, by - 18, rx, by, cyanSoft);

        // Top-Center Telemetry Strip: Suit Name + Atmospheric / Low Earth Orbit Status
        boolean inSpace = player.getEntityWorld().getRegistryKey().getValue().getPath().equals("low_orbit");
        boolean highAlt = !inSpace && player.getY() >= 240.0;
        String envTag = inSpace ? "LOW EARTH ORBIT · ZERO-G"
            : (highAlt ? "UPPER ATMOSPHERE · RE-ENTRY READY"
            : (suit.flightMode() == SuitData.FLIGHT_SUPERSONIC ? "MACH 3.2 · SUPERSONIC" : "STARK OS v9.0 · ONLINE"));
        int envCol = inSpace ? 0xFF38BDF8 : (highAlt ? 0xFFF59E0B : (suit.flightMode() == SuitData.FLIGHT_SUPERSONIC ? 0xFF22D3EE : 0xCC7DD3FC));
        int tw = tr.getWidth(envTag);
        int tx = sw / 2 - tw / 2 + ox / 2;
        int topBarY = 6 + oy / 2;
        ctx.fill(tx - 8, topBarY - 2, tx + tw + 8, topBarY + 10, 0x66041222);
        ctx.fill(tx - 8, topBarY - 2, tx + tw + 8, topBarY - 1, cyanSoft);
        ctx.drawTextWithShadow(tr, envTag, tx, topBarY, envCol);
    }

    // --- 1. LEFT VERTICAL TAS / MSL ALTITUDE & SPEED TAPE (Avengers 2012 Style) ---
    private static void renderLeftAltitudeSpeedTape(DrawContext ctx, TextRenderer tr, PlayerEntity player, int sh,
                                                    int cyan, int cyanSoft, int red, int redSoft) {
        int x = 14;
        int topY = 18;
        int botY = sh - 22;
        int midY = (topY + botY) / 2;

        // Vertical spine
        ctx.fill(x, topY, x + 1, botY, cyanSoft);
        ctx.fill(x + 16, midY - 12, x + 17, botY - 8, redSoft);

        // Top TAS / Speed scale
        double speedMs = player.getVelocity().length() * 20.0;
        int knots = (int) Math.round(speedMs * 19.4);
        ctx.drawTextWithShadow(tr, "TAS", x - 4, topY - 10, 0xCC94A3B8);
        for (int i = 0; i < 6; i++) {
            int ty = topY + 6 + i * 14;
            if (ty >= midY - 22) break;
            ctx.fill(x, ty, x + (i % 2 == 0 ? 7 : 4), ty + 1, i < 2 ? red : cyanSoft);
        }
        String machTag = speedMs >= 28 ? "M2" : (speedMs >= 16 ? "M1" : (knots + "KT"));
        ctx.drawTextWithShadow(tr, "< " + machTag, x + 10, topY + 12, speedMs >= 25 ? red : 0xFFE0F2FE);

        // Middle MSL Altitude Box (like the "38" box in the reference image!)
        ctx.drawTextWithShadow(tr, "MSL", x + 2, midY - 22, 0xCC94A3B8);
        int alt = (int) Math.round(player.getY());
        String altStr = String.valueOf(alt);
        ctx.fill(x + 2, midY - 7, x + 32, midY + 7, 0xAA08182A);
        ctx.fill(x + 2, midY - 7, x + 32, midY - 6, cyan);
        ctx.fill(x + 2, midY + 6, x + 32, midY + 7, cyan);
        ctx.fill(x + 31, midY - 7, x + 32, midY + 7, cyan);
        ctx.drawTextWithShadow(tr, altStr, x + 17 - tr.getWidth(altStr) / 2, midY - 3, 0xFFFFFFFF);

        // Lower graduated altitude ticks
        for (int ty = midY + 12; ty < botY - 8; ty += 6) {
            boolean major = ((ty - midY) % 18 == 0);
            ctx.fill(x, ty, x + (major ? 10 : 5), ty + 1, major ? red : cyanSoft);
        }
    }

    // --- 2. BOTTOM-LEFT WEAPON BANKS (BANK A / BANK B + Cooldowns) ---
    private static void renderBottomLeftWeaponBanks(DrawContext ctx, TextRenderer tr, SuitData suit, int sh,
                                                    int cyan, int cyanSoft, int red) {
        List<SuitWeapon> weapons = suit.getWeapons();
        SuitWeapon active = suit.getActiveWeapon();
        int bx = 42;
        int startY = sh - 68;

        ctx.drawTextWithShadow(tr, "WEAPON BANKS  [F] FIRE · [R] WHEEL", bx, startY - 10, 0xCC7DD3FC);
        int shown = Math.min(4, weapons.size());
        for (int i = 0; i < shown; i++) {
            SuitWeapon w = weapons.get(i);
            boolean isSel = (w == active);
            int y = startY + i * 14;
            long cdMs = getCooldownRemainingMs(w.ordinal());
            float pct = 1.0f - getCooldownProgress(w.ordinal());

            ctx.fill(bx, y, bx + 122, y + 11, isSel ? 0x88082036 : 0x55040E1A);
            ctx.fill(bx, y, bx + 2, y + 11, isSel ? red : cyanSoft);

            String label = w.getDisplayName().toUpperCase();
            if (label.length() > 14) label = label.substring(0, 14);
            ctx.drawTextWithShadow(tr, label, bx + 5, y + 2, isSel ? 0xFFFFFFFF : 0xFF94A3B8);

            // Mini status bar + %
            int barX = bx + 84, barW = 24;
            ctx.fill(barX, y + 4, barX + barW, y + 7, 0x881E293B);
            ctx.fill(barX, y + 4, barX + Math.round(barW * pct), y + 7, cdMs > 0 ? 0xFFF59E0B : (isSel ? red : cyan));
            String pctTxt = cdMs > 0 ? Math.round(pct * 100) + "%" : "OK";
            ctx.drawTextWithShadow(tr, pctTxt, barX + barW + 3, y + 2, cdMs > 0 ? 0xFFF59E0B : 0xFF4ADE80);
        }
    }

    // --- 3. CENTER CURVED PITCH ARC + HEADING + RED/CYAN TARGET LOCK RING ---
    private static void renderCenterCurvedPitchAndTarget(DrawContext ctx, TextRenderer tr, PlayerEntity player, int sw, int sh,
                                                         int cyan, int cyanSoft, int red, int redSoft, long cdRem, float cdPct) {
        int cx = sw / 2, cy = sh / 2;
        float pitch = player.getPitch();
        int pitchOff = MathHelper.clamp((int) (pitch * 0.45f), -22, 22);

        // Twin curved semi-circular pitch gauge arcs around center reticle (Avengers 2012!)
        int arcR = 36;
        for (int deg = -55; deg <= 55; deg += 5) {
            double rad = Math.toRadians(deg);
            int dx = (int) Math.round(Math.cos(rad) * arcR);
            int dy = (int) Math.round(Math.sin(rad) * arcR);
            int col = (deg % 20 == 0) ? cyan : cyanSoft;
            ctx.fill(cx - dx, cy + dy, cx - dx + 2, cy + dy + 1, col);
            ctx.fill(cx + dx - 1, cy + dy, cx + dx + 1, cy + dy + 1, col);
        }
        // Horizontal horizon wings extending outward from the semi-circles
        ctx.fill(cx - 72, cy + pitchOff, cx - 40, cy + pitchOff + 1, cyanSoft);
        ctx.fill(cx + 40, cy + pitchOff, cx + 72, cy + pitchOff + 1, cyanSoft);

        // Heading compass readout right above center reticle
        float yaw = ((player.getYaw() % 360) + 360) % 360;
        String heading = getCardinal(yaw) + " " + String.format("%03d", (int) yaw);
        ctx.drawTextWithShadow(tr, heading, cx - tr.getWidth(heading) / 2, cy - 34, 0xDDE0F2FE);

        // Cooldown arc when firing
        if (cdRem > 0) {
            int segs = 20, filled = Math.round((1.0f - cdPct) * segs);
            for (int i = 0; i < segs; i++) {
                double a = -Math.PI / 2.0 + i * (Math.PI * 2.0 / segs);
                int px = cx + (int) Math.round(Math.cos(a) * 14);
                int py = cy + (int) Math.round(Math.sin(a) * 14);
                ctx.fill(px, py, px + 2, py + 2, i < filled ? 0xFFF59E0B : 0x44334155);
            }
        }

        // Avengers 2012 Red & Cyan Rotating Target Lock Circle!
        LivingEntity target = raycastTarget(player, 48.0);
        if (target != null) {
            if (target.getId() != lastLockedEntityId) {
                lastLockedEntityId = target.getId();
                JarvisVoiceManager.play("target_locked");
            }
            double rot = (System.currentTimeMillis() % 3000L) / 3000.0 * Math.PI * 2.0;
            // Outer red targeting ring
            for (int i = 0; i < 36; i++) {
                if (i % 9 == 0) continue;
                double a = rot + i * (Math.PI * 2.0 / 36.0);
                int px = cx + (int) Math.round(Math.cos(a) * 24);
                int py = cy + (int) Math.round(Math.sin(a) * 24);
                ctx.fill(px - 1, py - 1, px + 1, py + 1, red);
            }
            // Inner cyan scanner ring
            for (int i = 0; i < 20; i++) {
                double a = -rot + i * (Math.PI * 2.0 / 20.0);
                int px = cx + (int) Math.round(Math.cos(a) * 17);
                int py = cy + (int) Math.round(Math.sin(a) * 17);
                ctx.fill(px, py, px + 1, py + 1, cyan);
            }
            // Diagonal callout line & target data box
            ctx.fill(cx + 24, cy - 18, cx + 44, cy - 17, red);
            String tName = target.getName().getString().toUpperCase();
            String tStats = String.format("HP %.0f/%.0f · %.0fm", target.getHealth(), target.getMaxHealth(), player.distanceTo(target));
            ctx.drawTextWithShadow(tr, "TARGET: " + tName, cx + 46, cy - 24, red);
            ctx.drawTextWithShadow(tr, tStats, cx + 46, cy - 13, 0xFFE0F2FE);
        } else {
            lastLockedEntityId = -1;
        }
    }

    // --- 4. RIGHT-SIDE RADIAL "SUIT DIAGNOSTICS" CLUSTER + WIREFRAME SUIT + FLIGHT MODE ---
    private static void renderRightSuitDiagnosticsCluster(DrawContext ctx, TextRenderer tr, PlayerEntity player,
                                                          SuitData suit, ReactorData reactor, int sw, int sh,
                                                          int cyan, int cyanSoft, int red) {
        int rcx = sw - 18;
        int rcy = sh / 2 - 4;
        float energyPct = (reactor != null && reactor.getMaxEnergy() > 0)
            ? Math.min(1.0f, (float) reactor.energy() / reactor.getMaxEnergy()) : 0f;
        float hpPct = player.getMaxHealth() > 0 ? player.getHealth() / player.getMaxHealth() : 1f;
        int suitCol = hpPct < 0.35f ? red : (hpPct < 0.65f ? 0xFFF59E0B : cyan);

        // Large curved radial diagnostic arcs curving from the right edge (just like the reference image!)
        int[] radii = {76, 58, 40};
        for (int ri = 0; ri < radii.length; ri++) {
            int rad = radii[ri];
            for (int deg = 112; deg <= 248; deg += 3) {
                double a = Math.toRadians(deg);
                int px = rcx + (int) Math.round(Math.cos(a) * rad);
                int py = rcy + (int) Math.round(Math.sin(a) * rad);
                int col = (ri == 1 && deg > 140 && deg < 215) ? (energyPct < 0.2f ? red : cyan) : cyanSoft;
                ctx.fill(px, py, px + 2, py + 2, col);
            }
        }

        // Top-right speed & title arc readout
        double speedKnots = player.getVelocity().length() * 20.0 * 19.4;
        String speedLabel = String.format("%.0f KNOTS", speedKnots);
        ctx.drawTextWithShadow(tr, speedLabel, sw - tr.getWidth(speedLabel) - 10, rcy - 68, 0xFFE0F2FE);
        ctx.drawTextWithShadow(tr, "SUIT DIAGNOSTICS", sw - 106, rcy - 54, 0xCC7DD3FC);

        // Mini Wireframe Iron Man Suit Silhouette with per-subsystem real-time Battle-Damage colors!
        int sx = sw - 46, sy = rcy - 24;
        int headCol = pieceIntegrityColor(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD), cyan, red);
        int chestCol = pieceIntegrityColor(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST), cyan, red);
        int legsCol = pieceIntegrityColor(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.LEGS), cyan, red);
        int bootsCol = pieceIntegrityColor(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.FEET), cyan, red);
        // Head + glowing eyes
        drawWireBox(ctx, sx - 5, sy, 10, 9, headCol);
        ctx.fill(sx - 3, sy + 3, sx - 1, sy + 5, 0xFFFFFFFF);
        ctx.fill(sx + 1, sy + 3, sx + 3, sy + 5, 0xFFFFFFFF);
        // Torso + glowing Arc Reactor core
        drawWireBox(ctx, sx - 9, sy + 10, 18, 18, chestCol);
        ctx.fill(sx - 2, sy + 14, sx + 2, sy + 18, energyPct < 0.2f ? red : 0xFFFFFFFF);
        // Shoulders & Arms
        drawWireBox(ctx, sx - 15, sy + 10, 5, 16, chestCol);
        drawWireBox(ctx, sx + 10, sy + 10, 5, 16, chestCol);
        // Thighs & Boots
        drawWireBox(ctx, sx - 8, sy + 29, 6, 8, legsCol);
        drawWireBox(ctx, sx + 2, sy + 29, 6, 8, legsCol);
        drawWireBox(ctx, sx - 8, sy + 38, 6, 7, bootsCol);
        drawWireBox(ctx, sx + 2, sy + 38, 6, 7, bootsCol);

        // RT Power & Suit Mastery beside silhouette
        int tx = sw - 118;
        ctx.drawTextWithShadow(tr, "RT PWR: " + Math.round(energyPct * 100) + "%", tx, rcy - 18, energyPct < 0.2f ? red : 0xFFFFFFFF);
        String aeStr = reactor != null ? (formatCompact(reactor.energy()) + " AE") : "OFFLINE";
        ctx.drawTextWithShadow(tr, aeStr, tx, rcy - 7, 0xFF7DD3FC);
        ctx.drawTextWithShadow(tr, "Mk." + suit.getMasteryRoman(), tx, rcy + 4, 0xFFFDE047);

        // FLIGHT MODE angled panel below diagnostics (just like "FLIGHT MODE" in the image!)
        int fmy = rcy + 30;
        int mode = Math.floorMod(suit.flightMode(), 3);
        int modeCol = mode == SuitData.FLIGHT_SUPERSONIC ? red : (mode == SuitData.FLIGHT_FAST ? 0xFFF59E0B : cyan);
        ctx.fill(sw - 108, fmy, sw - 8, fmy + 24, 0x88061424);
        ctx.fill(sw - 108, fmy, sw - 8, fmy + 1, modeCol);
        ctx.fill(sw - 108, fmy, sw - 106, fmy + 24, modeCol);
        ctx.drawTextWithShadow(tr, "FLIGHT MODE [Z]", sw - 103, fmy + 3, 0xFF94A3B8);
        ctx.drawTextWithShadow(tr, suit.getFlightModeName(), sw - 103, fmy + 13, modeCol);

        // Veronica status subtle line at top-left
        if (veronicaOnline) {
            ctx.drawTextWithShadow(tr, "VERONICA ONLINE [" + veronicaSuitName + "]", 44, 10, 0xAA4ADE80);
        }
    }

    // --- 5. BOTTOM-RIGHT 4 CIRCULAR SYSTEM STATUS BADGES (FLT, SHD, CLK, DST) ---
    private static void renderBottomRightCircularBadges(DrawContext ctx, TextRenderer tr, SuitData suit, int sw, int sh,
                                                        int cyan, int red) {
        String[] labels = {"FLT", "SHD", "CLK", "DST"};
        boolean[] states = {
            suit.hasAbility(SuitAbility.FLIGHT) && suit.flightEnabled(),
            suit.hasAbility(SuitAbility.ENERGY_SHIELD) && suit.shieldEnabled(),
            suit.hasAbility(SuitAbility.STEALTH_CLOAK) && suit.stealthEnabled(),
            suit.blockDestruction()
        };
        int[] cols = {cyan, 0xFF22D3EE, 0xFFC084FC, red};

        int y = sh - 22;
        int startX = sw - 116;
        for (int i = 0; i < 4; i++) {
            int cx = startX + i * 28;
            int col = states[i] ? cols[i] : 0x55475569;
            // Circular ring
            for (int d = 0; d < 20; d++) {
                double a = d * Math.PI * 2.0 / 20.0;
                int px = cx + (int) Math.round(Math.cos(a) * 11);
                int py = y + (int) Math.round(Math.sin(a) * 11);
                ctx.fill(px, py, px + 2, py + 2, col);
            }
            ctx.drawTextWithShadow(tr, labels[i], cx - tr.getWidth(labels[i]) / 2, y - 3, states[i] ? 0xFFFFFFFF : 0xFF64748B);
        }
    }

    private static void renderHelmetBootSequence(DrawContext ctx, TextRenderer tr, int sw, int sh, int cyan, long elapsedMs) {
        if (elapsedMs < 320L) {
            // Metallic faceplate shutters slamming closed!
            float p = elapsedMs / 320.0f;
            int shutterH = (int) ((sh / 2.0f) * (1.0f - Math.abs(p - 0.5f) * 1.4f));
            ctx.fill(0, 0, sw, Math.max(0, shutterH), 0xDD0B1220);
            ctx.fill(0, sh - Math.max(0, shutterH), sw, sh, 0xDD0B1220);
            ctx.fill(0, Math.max(0, shutterH) - 2, sw, Math.max(0, shutterH), cyan);
            ctx.fill(0, sh - Math.max(0, shutterH), sw, sh - Math.max(0, shutterH) + 2, cyan);
        } else {
            // Stark OS v5.0 holographic boot telemetry!
            float fade = 1.0f - ((elapsedMs - 320L) / 1380.0f);
            int alpha = Math.max(0, Math.min(220, (int) (fade * 220)));
            int col = (alpha << 24) | (cyan & 0x00FFFFFF);
            int cx = sw / 2, cy = sh / 2 - 48;
            String l1 = "STARK OS v5.0 // INITIALIZING HUD OPTICS...";
            String l2 = elapsedMs > 700L ? "ARC CORE SYNC... [OK]   WEAPONS MATRIX... [ONLINE]" : "CALIBRATING FLIGHT STABILIZERS...";
            ctx.drawTextWithShadow(tr, l1, cx - tr.getWidth(l1) / 2, cy, col);
            ctx.drawTextWithShadow(tr, l2, cx - tr.getWidth(l2) / 2, cy + 12, (alpha << 24) | 0xE0F2FE);
        }
    }

    private static int pieceIntegrityColor(net.minecraft.item.ItemStack stack, int cyan, int red) {
        if (stack == null || stack.isEmpty()) return 0x66475569;
        if (stack.getMaxDamage() <= 0) return cyan;
        float pct = 1.0f - ((float) stack.getDamage() / stack.getMaxDamage());
        if (pct < 0.35f) return ((System.currentTimeMillis() / 250L) % 2 == 0) ? red : 0xFFFF8800;
        if (pct < 0.70f) return 0xFFF59E0B;
        return cyan;
    }

    private static void drawWireBox(DrawContext ctx, int x, int y, int w, int h, int col) {
        ctx.fill(x, y, x + w, y + 1, col);
        ctx.fill(x, y + h - 1, x + w, y + h, col);
        ctx.fill(x, y, x + 1, y + h, col);
        ctx.fill(x + w - 1, y, x + w, y + h, col);
    }

    private static void renderMachSpeedlines(DrawContext ctx, int sw, int sh, int color) {
        int cx = sw / 2, cy = sh / 2;
        long t = System.currentTimeMillis() / 35L;
        for (int i = 0; i < 18; i++) {
            double angle = (i * (Math.PI * 2.0 / 18.0)) + ((t % 6) * 0.04);
            float r1 = Math.min(sw, sh) * 0.34f + ((t + i * 7) % 24);
            float r2 = r1 + 32f;
            int x1 = cx + (int) (Math.cos(angle) * r1);
            int y1 = cy + (int) (Math.sin(angle) * r1);
            int x2 = cx + (int) (Math.cos(angle) * r2);
            int y2 = cy + (int) (Math.sin(angle) * r2);
            ctx.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 2, Math.max(y1, y2) + 2, color);
        }
    }

    private static LivingEntity raycastTarget(PlayerEntity player, double range) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d end = start.add(look.multiply(range));
        Box searchBox = player.getBoundingBox().stretch(look.multiply(range)).expand(1.5);
        List<Entity> candidates = player.getEntityWorld().getOtherEntities(player, searchBox,
            e -> e instanceof LivingEntity le && le.isAlive() && !le.isSpectator());

        LivingEntity best = null;
        double bestDist = range * range;
        for (Entity e : candidates) {
            Box box = e.getBoundingBox().expand(0.45);
            var hit = box.raycast(start, end);
            if (hit.isPresent()) {
                double d = start.squaredDistanceTo(hit.get());
                if (d < bestDist) {
                    bestDist = d;
                    best = (LivingEntity) e;
                }
            }
        }
        return best;
    }

    private static String getCardinal(float yaw) {
        float norm = ((yaw % 360) + 360) % 360;
        if (norm >= 337.5 || norm < 22.5) return "S";
        if (norm < 67.5) return "SW";
        if (norm < 112.5) return "W";
        if (norm < 157.5) return "NW";
        if (norm < 202.5) return "N";
        if (norm < 247.5) return "NE";
        if (norm < 292.5) return "E";
        return "SE";
    }

    private static void renderGhostBlockJadeTooltip(DrawContext ctx, TextRenderer tr, Attack3DRenderer.GhostHoverInfo info) {
        int sw = ctx.getScaledWindowWidth();
        String name = info.block().getName().getString();
        String status = info.placed() ? ("Blueprint: Placed ✓ (" + info.machineName() + ")") : ("Blueprint: Place Here (" + info.machineName() + ")");
        String modTag = "IronCraft";

        int textW = Math.max(tr.getWidth(name), Math.max(tr.getWidth(status), tr.getWidth(modTag)));
        int boxW = 30 + textW + 10;
        int boxH = 38;
        int x = (sw - boxW) / 2;
        int y = 26;

        ctx.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, 0x4438BDF8);
        ctx.fill(x, y, x + boxW, y + boxH, 0xC8051222);
        int borderCol = info.placed() ? 0xFF4ADE80 : 0xFF38BDF8;
        ctx.fill(x, y, x + boxW, y + 1, borderCol);
        ctx.fill(x, y + boxH - 1, x + boxW, y + boxH, borderCol);
        ctx.fill(x, y, x + 1, y + boxH, borderCol);
        ctx.fill(x + boxW - 1, y, x + boxW, y + boxH, borderCol);

        ctx.drawItem(new net.minecraft.item.ItemStack(info.block()), x + 7, y + 11);
        ctx.drawTextWithShadow(tr, name, x + 28, y + 5, 0xFFFFFFFF);
        ctx.drawTextWithShadow(tr, status, x + 28, y + 16, info.placed() ? 0xFF4ADE80 : 0xFF7DD3FC);
        ctx.drawTextWithShadow(tr, net.minecraft.text.Text.literal(modTag).formatted(net.minecraft.util.Formatting.BLUE, net.minecraft.util.Formatting.ITALIC), x + 28, y + 26, 0xFF60A5FA);
    }

    private static void renderEnergyShieldShimmer(DrawContext ctx, int sw, int sh, int rgb) {
        double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() * 0.004);
        int a1 = (int) (32 + pulse * 36);
        int a2 = (int) (14 + pulse * 18);
        int edge = (a1 << 24) | (rgb & 0xFFFFFF);
        int inner = (a2 << 24) | (rgb & 0xFFFFFF);
        // Subtle hexagonal hard-light peripheral frame around viewport edges
        ctx.fill(0, 0, sw, 2, edge);
        ctx.fill(0, sh - 2, sw, sh, edge);
        ctx.fill(0, 2, 2, sh - 2, edge);
        ctx.fill(sw - 2, 2, sw, sh - 2, edge);
        ctx.fill(2, 2, sw - 2, 5, inner);
        ctx.fill(2, sh - 5, sw - 2, sh - 2, inner);
        ctx.fill(2, 5, 5, sh - 5, inner);
        ctx.fill(sw - 5, 5, sw - 2, sh - 5, inner);
    }

    private static void renderCrackedVisorOverlay(DrawContext ctx, TextRenderer tr, int sw, int sh, float severity) {
        int crackCol = 0xAAFFE4E6;
        int redTint = ((int) (24 + severity * 34) << 24) | 0xEF4444;
        // Subtle crimson corner damage vignette
        ctx.fill(0, 0, sw, 4, redTint);
        ctx.fill(0, sh - 4, sw, sh, redTint);
        // Spiderweb glass crack fractures radiating from top-left and bottom-right visor corners!
        for (int i = 0; i < 38; i++) {
            ctx.fill(i * 2, i, i * 2 + 2, i + 1, crackCol);
            if (i > 12 && i < 28) ctx.fill(i * 2, i + (i - 12), i * 2 + 1, i + (i - 12) + 2, crackCol);
            ctx.fill(sw - i * 2 - 2, sh - i - 1, sw - i * 2, sh - i, crackCol);
            if (i > 10 && i < 26) ctx.fill(sw - i * 2 - (i - 10), sh - i - 1, sw - i * 2 - (i - 10) + 2, sh - i, crackCol);
        }
        if ((System.currentTimeMillis() / 450L) % 2 == 0) {
            String warn = "⚠ VISOR INTEGRITY CRITICAL — REPAIR AT STARK SUPERCHARGER";
            ctx.drawTextWithShadow(tr, warn, sw / 2 - tr.getWidth(warn) / 2, 12, 0xFFEF4444);
        }
    }

    private static String formatCompact(int val) {
        if (val >= 1_000_000) return String.format("%.2fM", val / 1_000_000.0);
        if (val >= 10_000) return String.format("%.1fk", val / 1_000.0);
        return String.format("%,d", val);
    }
}
