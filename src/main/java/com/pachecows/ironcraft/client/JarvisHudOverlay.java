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
 * Movie-accurate MCU Iron Man Helmet HUD:
 * Curved translucent peripheral visor arcs, circular Arc Reactor ring gauge,
 * flight artificial horizon pitch ladder, per-weapon cooldown arcs, and live target scanner.
 */
public class JarvisHudOverlay {
    // Per-weapon cooldowns: weaponOrdinal -> [endTimeMs, durationMs]
    private static final Map<Integer, long[]> WEAPON_COOLDOWNS = new HashMap<>();
    private static boolean veronicaOnline = false;
    private static double veronicaX = 0, veronicaY = 170, veronicaZ = 0;
    private static String veronicaSuitName = "Mark XLIV (Hulkbuster)";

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
        if (suit == null) return;

        boolean wearingHelmet = SuitHelper.isWearingHelmet(player);
        if (!suit.hasAbility(SuitAbility.JARVIS_HUD) && !wearingHelmet) return;

        TextRenderer tr = client.textRenderer;
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        int accent = suit.customGlowRgb() >= 0 ? suit.getGlowColor()
            : (reactor != null ? reactor.getTier().getGlowColor() : suit.getGlowColor());
        int accentOpaque = 0xFF000000 | accent;
        int accentSoft = 0x55000000 | accent;

        SuitWeapon active = suit.getActiveWeapon();
        int activeOrd = active != null ? active.ordinal() : -1;
        long cdRemaining = activeOrd >= 0 ? getCooldownRemainingMs(activeOrd) : 0L;
        float cdPct = activeOrd >= 0 ? getCooldownProgress(activeOrd) : 0f;

        if (wearingHelmet) {
            renderCurvedVisorArcs(ctx, sw, sh, accentSoft, accentOpaque);
            renderCompassBar(ctx, tr, player, sw, accentOpaque, accentSoft);
            renderFlightPitchLadder(ctx, player, sw, sh, accentSoft);
            // Mach Supersonic Speedlines when sprint-flying!
            if (player.getAbilities().flying && player.isSprinting()) {
                renderMachSpeedlines(ctx, sw, sh, accentSoft);
            }
            renderMovieReticleAndScanner(ctx, tr, player, sw, sh, accentOpaque, accentSoft, cdRemaining, cdPct);
        }

        renderCircularArcCore(ctx, tr, suit, reactor, accentOpaque, accentSoft);
        renderFloatingWeaponDock(ctx, tr, player, suit, sw, sh, accentOpaque, accentSoft, cdRemaining, cdPct);
    }

    // --- Curved MCU Helmet Visor Optical Framing ---
    private static void renderCurvedVisorArcs(DrawContext ctx, int sw, int sh, int soft, int bright) {
        int cy = sh / 2;
        int arcH = Math.min(sh - 40, 170);
        // Smooth curved left & right optical arcs
        for (int dy = -arcH / 2; dy <= arcH / 2; dy += 2) {
            float norm = dy / (arcH / 2.0f);
            int curve = Math.round((1.0f - norm * norm) * 18.0f);
            int lx = 10 + curve;
            int rx = sw - 10 - curve;
            int col = (Math.abs(dy) % 16 == 0) ? bright : soft;
            ctx.fill(lx, cy + dy, lx + 2, cy + dy + 2, col);
            ctx.fill(rx - 2, cy + dy, rx, cy + dy + 2, col);
            if (Math.abs(dy) % 24 == 0) {
                ctx.fill(lx + 3, cy + dy, lx + 8, cy + dy + 1, soft);
                ctx.fill(rx - 8, cy + dy, rx - 3, cy + dy + 1, soft);
            }
        }
    }

    // --- Flight Artificial Horizon / Pitch Ladder (Iron Man 1 Flight Test style!) ---
    private static void renderMachSpeedlines(DrawContext ctx, int sw, int sh, int color) {
        int cx = sw / 2, cy = sh / 2;
        long phase = (System.currentTimeMillis() / 40L) % 8L;
        for (int i = 0; i < 16; i++) {
            double a = (i * Math.PI / 8.0) + phase * 0.03;
            int r1 = Math.min(sw, sh) / 2 - 28;
            int r2 = Math.min(sw, sh) / 2 + 12;
            for (int r = r1; r < r2; r += 6) {
                int px = cx + (int) Math.round(Math.cos(a) * r);
                int py = cy + (int) Math.round(Math.sin(a) * r);
                ctx.fill(px, py, px + 2, py + 2, color);
            }
        }
    }

    private static void renderFlightPitchLadder(DrawContext ctx, PlayerEntity player, int sw, int sh, int soft) {
        if (!player.getAbilities().flying) return;
        int cx = sw / 2, cy = sh / 2;
        int offset = Math.round(player.getPitch() * 0.45f);
        for (int step = -2; step <= 2; step++) {
            int y = cy + step * 18 - offset;
            if (y < cy - 55 || y > cy + 55) continue;
            int len = (step == 0) ? 16 : 9;
            ctx.fill(cx - 44 - len, y, cx - 44, y + 1, soft);
            ctx.fill(cx + 44, y, cx + 44 + len, y + 1, soft);
        }
    }

    // --- Top-Left Circular Arc Reactor Core Ring Gauge (borderless movie HUD!) ---
    private static void renderCircularArcCore(DrawContext ctx, TextRenderer tr, SuitData suit, ReactorData reactor,
                                              int accent, int accentSoft) {
        int cx = 34, cy = 34, r = 20;
        float pct = (reactor != null && reactor.getMaxEnergy() > 0) ? (float) reactor.energy() / reactor.getMaxEnergy() : 0f;
        int ringCol = pct > 1.0f ? 0xFFC084FC : (pct < 0.2f ? 0xFFEF4444 : accent);

        // 36-segment circular glowing Arc Reactor ring!
        int segs = 36;
        int filled = Math.min(segs, Math.round(Math.min(1f, pct) * segs));
        for (int i = 0; i < segs; i++) {
            double a = -Math.PI / 2.0 + i * (Math.PI * 2.0 / segs);
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int py = cy + (int) Math.round(Math.sin(a) * r);
            ctx.fill(px - 1, py - 1, px + 1, py + 1, i < filled ? ringCol : 0x551E293B);
        }
        // Inner subtle rotating ring
        double rot = (System.currentTimeMillis() % 5000L) / 5000.0 * Math.PI * 2.0;
        for (int i = 0; i < 12; i++) {
            double a = rot + i * (Math.PI * 2.0 / 12.0);
            int px = cx + (int) Math.round(Math.cos(a) * (r - 5));
            int py = cy + (int) Math.round(Math.sin(a) * (r - 5));
            ctx.fill(px, py, px + 1, py + 1, accentSoft);
        }

        String pctText = reactor != null ? (Math.round(pct * 100) + "%") : "OFF";
        ctx.drawTextWithShadow(tr, pctText, cx - tr.getWidth(pctText) / 2, cy - 4, 0xFFFFFFFF);

        // Floating movie-style telemetry callouts beside the circular core
        int tx = 62;
        ctx.fill(54, 24, 60, 25, accent); // Callout vector tick
        ctx.drawTextWithShadow(tr, "J.A.R.V.I.S. // " + suit.suitName() + " [Mk." + suit.getMasteryRoman() + "]", tx, 15, 0xFFE0F2FE);
        String energyStr = reactor != null
            ? formatCompact(reactor.energy()) + " / " + formatCompact(reactor.getMaxEnergy()) + " AE  (+" + formatCompact(reactor.getRechargePerSec(false)) + "/s)"
            : "ARC CORE OFFLINE";
        ctx.drawTextWithShadow(tr, energyStr, tx, 27, 0xFFF8FAFC);
        ctx.drawTextWithShadow(tr, suit.getAlloy().getDisplayName() + " · " + suit.getScale().getDisplayName().split(" ")[0], tx, 39, 0xFF7DD3FC);
        String satLine = veronicaOnline ? ("VERONICA: ORBITAL [" + veronicaSuitName + "]") : "VERONICA: OFFLINE (Launch Pad Required)";
        ctx.drawTextWithShadow(tr, satLine, tx, 51, veronicaOnline ? 0xFF4ADE80 : 0xFF64748B);
    }

    // --- Bottom-Right Floating Tactical Weapons & Per-Weapon Cooldown ---
    private static void renderFloatingWeaponDock(DrawContext ctx, TextRenderer tr, PlayerEntity player, SuitData suit,
                                                 int sw, int sh, int accent, int accentSoft, long cdRemaining, float cdPct) {
        SuitWeapon active = suit.getActiveWeapon();
        String wpnTitle = active != null ? active.getDisplayName().toUpperCase() : "NO WEAPON";
        String cdLabel = cdRemaining > 0 ? String.format("%.1fs", cdRemaining / 1000.0) : "READY";
        String wpnMeta = "[F] FIRE · [R] WHEEL" + (active != null ? " · " + active.getEnergyCost() + " AE" : "");

        double speed = player.getVelocity().horizontalLength() * 20.0;
        String telemetry = String.format("ALT %dm  ·  SPD %.1f m/s", (int) player.getY(), speed);

        int w = Math.max(206, Math.max(tr.getWidth(wpnTitle) + tr.getWidth(cdLabel) + 26, tr.getWidth(wpnMeta) + 18));
        int x = sw - w - 16;
        int y = sh - 66;

        // Clean borderless translucent backing with crisp right accent spine
        ctx.fill(x, y, x + w, y + 56, 0x55041020);
        ctx.fill(x + w - 2, y, x + w, y + 56, accent);
        ctx.fill(x + w - 42, y, x + w, y + 1, accent);

        ctx.drawTextWithShadow(tr, wpnTitle, x + 6, y + 4, 0xFFFDE047);
        ctx.drawTextWithShadow(tr, cdLabel, x + w - tr.getWidth(cdLabel) - 7, y + 4, cdRemaining > 0 ? 0xFFF97316 : 0xFF4ADE80);

        // Live Per-Weapon Cooldown Bar
        int cbx = x + 6, cby = y + 15, cbw = w - 14;
        ctx.fill(cbx, cby, cbx + cbw, cby + 3, 0x880F172A);
        ctx.fill(cbx, cby, cbx + Math.round(cbw * (1.0f - cdPct)), cby + 3, cdRemaining > 0 ? 0xFFF59E0B : accent);

        ctx.drawTextWithShadow(tr, wpnMeta, x + 6, y + 22, 0xFFCBD5E1);

        int px = x + 6, py = y + 34;
        px = drawStatusPill(ctx, tr, px, py, "FLT", suit.hasAbility(SuitAbility.FLIGHT) && suit.flightEnabled(), 0x38BDF8);
        px = drawStatusPill(ctx, tr, px + 3, py, "SHD", suit.hasAbility(SuitAbility.ENERGY_SHIELD) && suit.shieldEnabled(), 0x22D3EE);
        px = drawStatusPill(ctx, tr, px + 3, py, "CLK", suit.hasAbility(SuitAbility.STEALTH_CLOAK) && suit.stealthEnabled(), 0xC084FC);
        drawStatusPill(ctx, tr, px + 3, py, "DST", suit.blockDestruction(), 0xEF4444);

        ctx.drawTextWithShadow(tr, telemetry, x + 6, y + 47, 0xFF7DD3FC);
    }

    private static int drawStatusPill(DrawContext ctx, TextRenderer tr, int x, int y, String label, boolean on, int rgb) {
        int w = tr.getWidth(label) + 8;
        ctx.fill(x, y, x + w, y + 10, on ? (0xAA000000 | ((rgb >> 1) & 0x7F7F7F)) : 0x550A1324);
        ctx.fill(x, y, x + w, y + 1, on ? (0xFF000000 | rgb) : 0x44475569);
        ctx.drawTextWithShadow(tr, label, x + 4, y + 1, on ? 0xFFFFFFFF : 0xFF64748B);
        return x + w;
    }

    private static void renderCompassBar(DrawContext ctx, TextRenderer tr, PlayerEntity player, int sw, int accent, int accentSoft) {
        int bw = 150, x = (sw - bw) / 2, y = 8;
        ctx.fill(x, y + 12, x + bw, y + 13, accentSoft);
        float yaw = MathHelper.wrapDegrees(player.getYaw());
        String heading = String.format("%s  ·  %03d°", getCardinal(yaw), Math.floorMod(Math.round(yaw + 180), 360));
        ctx.drawTextWithShadow(tr, heading, x + (bw - tr.getWidth(heading)) / 2, y + 2, 0xFFE0F2FE);
        ctx.fill(sw / 2 - 2, y + 11, sw / 2 + 2, y + 14, accent);
    }

    private static void renderMovieReticleAndScanner(DrawContext ctx, TextRenderer tr, PlayerEntity player,
                                                     int sw, int sh, int accent, int accentSoft,
                                                     long cdRemaining, float cdPct) {
        int cx = sw / 2, cy = sh / 2;
        double rot = (System.currentTimeMillis() % 6000L) / 6000.0 * Math.PI * 2.0;

        // Dual rotating movie reticle rings + live per-weapon recharge arc!
        int segs = 28;
        int readySegs = Math.round(segs * (1.0f - cdPct));
        for (int i = 0; i < segs; i++) {
            if (i % 7 == 0) continue;
            double a = -Math.PI / 2.0 + i * (Math.PI * 2.0 / segs);
            int px = cx + (int) Math.round(Math.cos(a) * 18);
            int py = cy + (int) Math.round(Math.sin(a) * 18);
            int col = (cdRemaining > 0 && i >= readySegs) ? 0x99F59E0B : accentSoft;
            ctx.fill(px, py, px + 1, py + 1, col);
        }
        for (int i = 0; i < 4; i++) {
            double a = rot + i * (Math.PI / 2.0);
            int px = cx + (int) Math.round(Math.cos(a) * 12);
            int py = cy + (int) Math.round(Math.sin(a) * 12);
            ctx.fill(px, py, px + 2, py + 2, accent);
        }

        if (cdRemaining > 0) {
            String timer = String.format("%.1fs", cdRemaining / 1000.0);
            ctx.drawTextWithShadow(tr, timer, cx - tr.getWidth(timer) / 2, cy + 22, 0xFFFBBF24);
        }

        LivingEntity target = findTarget(player, 48.0);
        if (target != null) {
            double dist = player.distanceTo(target);
            String name = target.getName().getString();
            String meta = String.format("LOCK %.1fm · %.0f/%.0f HP", dist, target.getHealth(), target.getMaxHealth());
            int tw = Math.max(106, Math.max(tr.getWidth(name), tr.getWidth(meta)) + 14);
            int tx = cx + 26, ty = cy - 14;
            ctx.fill(tx, ty, tx + tw, ty + 27, 0x77041020);
            ctx.fill(tx, ty, tx + 2, ty + 27, 0xFFEF4444);
            ctx.fill(cx + 18, cy, tx, cy + 1, 0xAAEF4444);
            ctx.drawTextWithShadow(tr, name, tx + 6, ty + 3, 0xFFFCA5A5);
            ctx.drawTextWithShadow(tr, meta, tx + 6, ty + 13, 0xFFE2E8F0);
            int hpW = tw - 12;
            float hpPct = Math.max(0f, Math.min(1f, target.getHealth() / Math.max(1f, target.getMaxHealth())));
            ctx.fill(tx + 6, ty + 23, tx + 6 + hpW, ty + 25, 0xFF1E293B);
            ctx.fill(tx + 6, ty + 23, tx + 6 + Math.round(hpW * hpPct), ty + 25, 0xFFEF4444);
        }
    }

    private static LivingEntity findTarget(PlayerEntity player, double range) {
        Vec3d start = player.getEyePos();
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        Vec3d end = start.add(dir.multiply(range));
        Box search = player.getBoundingBox().stretch(dir.multiply(range)).expand(1.5);
        List<Entity> candidates = player.getEntityWorld().getOtherEntities(player, search,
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

        // Jade / WTHIT + MCU Hologram hybrid card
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

    private static String formatCompact(int val) {
        if (val >= 1_000_000) return String.format("%.2fM", val / 1_000_000.0);
        if (val >= 10_000) return String.format("%.1fk", val / 1_000.0);
        return String.format("%,d", val);
    }
}
