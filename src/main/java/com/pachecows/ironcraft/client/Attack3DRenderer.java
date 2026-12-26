package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.network.AttackVisualPayload;
import com.pachecows.ironcraft.network.GantryVisualPayload;
import com.pachecows.ironcraft.network.MultiblockGhostPayload;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Attack3DRenderer {
    private static final List<ActiveEffect> EFFECTS = new ArrayList<>();
    private static final List<ActiveGantryVisual> GANTRIES = new ArrayList<>();
    private static net.minecraft.util.math.BlockPos ghostCenter = null;
    private static int ghostMachineType = 0;
    private static long ghostEndMs = 0L;

    public static void addMultiblockGhost(MultiblockGhostPayload p) {
        ghostCenter = p.center();
        ghostMachineType = p.machineType();
        ghostEndMs = System.currentTimeMillis() + 12_000L;
    }

    private static class ActiveGantryVisual {
        final Vec3d playerPos;
        final Vec3d standPos;
        final boolean equipping;
        final int color;
        final long startMs;
        final long durationMs;

        ActiveGantryVisual(GantryVisualPayload p) {
            this.playerPos = new Vec3d(p.playerX(), p.playerY(), p.playerZ());
            this.standPos = new Vec3d(p.standX(), p.standY(), p.standZ());
            this.equipping = p.equipping();
            this.color = p.colorRgb();
            this.startMs = System.currentTimeMillis();
            this.durationMs = Math.max(500L, p.durationTicks() * 50L);
        }
    }

    public static void addGantryVisual(GantryVisualPayload payload) {
        synchronized (GANTRIES) {
            GANTRIES.add(new ActiveGantryVisual(payload));
        }
    }

    private static class ActiveEffect {
        final SuitWeapon weapon;
        final boolean isRocketLaunch;
        final Vec3d start;
        final Vec3d end;
        final int color;
        final long startTimeMs;
        final long durationMs;

        ActiveEffect(SuitWeapon weapon, boolean isRocketLaunch, Vec3d start, Vec3d end, int color, int durationTicks) {
            this.weapon = weapon;
            this.isRocketLaunch = isRocketLaunch;
            this.start = start;
            this.end = end;
            this.color = color;
            this.startTimeMs = System.currentTimeMillis();
            this.durationMs = Math.max(150L, durationTicks * 50L);
        }

        float progress(long now) {
            return Math.min(1.0f, (float) (now - startTimeMs) / durationMs);
        }
    }

    public static void addVisual(AttackVisualPayload payload) {
        boolean isRocket = payload.weaponOrdinal() == -2;
        SuitWeapon[] vals = SuitWeapon.values();
        SuitWeapon w = payload.weaponOrdinal() >= 0 && payload.weaponOrdinal() < vals.length
            ? vals[payload.weaponOrdinal()] : SuitWeapon.REPULSOR;
        synchronized (EFFECTS) {
            EFFECTS.add(new ActiveEffect(
                w,
                isRocket,
                new Vec3d(payload.startX(), payload.startY(), payload.startZ()),
                new Vec3d(payload.endX(), payload.endY(), payload.endZ()),
                payload.colorRgb(),
                payload.durationTicks()
            ));
        }
    }

    public record GhostHoverInfo(net.minecraft.block.Block block, boolean placed, String machineName) {}

    public static GhostHoverInfo getLookedAtGhostBlock(net.minecraft.entity.player.PlayerEntity player) {
        if (ghostCenter == null || System.currentTimeMillis() >= ghostEndMs || player == null) return null;
        var world = player.getEntityWorld();
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f).normalize();
        String machine = switch (ghostMachineType) {
            case 0 -> "Veronica Launch Pad";
            case 1 -> "Particle Accelerator";
            default -> "Hall of Armor Gantry";
        };
        GhostHoverInfo best = null;
        double bestDist = 9.0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                var bp = ghostCenter.add(dx, 0, dz);
                boolean isCorner = (dx != 0 && dz != 0);
                var expected = switch (ghostMachineType) {
                    case 0 -> isCorner ? com.pachecows.ironcraft.registry.ModBlocks.ORBITAL_THRUSTER_VENT : com.pachecows.ironcraft.registry.ModBlocks.LAUNCH_PAD_CASING;
                    case 1 -> isCorner ? com.pachecows.ironcraft.registry.ModBlocks.PRISM_EMITTER_PILLAR : com.pachecows.ironcraft.registry.ModBlocks.ACCELERATOR_COIL;
                    default -> isCorner ? com.pachecows.ironcraft.registry.ModBlocks.GANTRY_SERVO_PYLON : com.pachecows.ironcraft.registry.ModBlocks.STARK_TITANIUM_CASING;
                };
                net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(bp);
                var hit = box.raycast(eye, eye.add(look.multiply(8.5)));
                if (hit.isPresent()) {
                    double d = hit.get().distanceTo(eye);
                    if (d < bestDist) {
                        bestDist = d;
                        best = new GhostHoverInfo(expected, world.getBlockState(bp).isOf(expected), machine);
                    }
                }
            }
        }
        return best;
    }

    private static void draw3DWireCube(MatrixStack.Entry entry, VertexConsumer vc, net.minecraft.util.math.BlockPos bp,
                                       float thickness, int r, int g, int b, int a) {
        double x0 = bp.getX() + 0.03, y0 = bp.getY() + 0.03, z0 = bp.getZ() + 0.03;
        double x1 = bp.getX() + 0.97, y1 = bp.getY() + 0.97, z1 = bp.getZ() + 0.97;
        Vec3d c000 = new Vec3d(x0, y0, z0), c100 = new Vec3d(x1, y0, z0), c101 = new Vec3d(x1, y0, z1), c001 = new Vec3d(x0, y0, z1);
        Vec3d c010 = new Vec3d(x0, y1, z0), c110 = new Vec3d(x1, y1, z0), c111 = new Vec3d(x1, y1, z1), c011 = new Vec3d(x0, y1, z1);
        draw3DCylinder(entry, vc, c000, c100, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c100, c101, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c101, c001, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c001, c000, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c010, c110, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c110, c111, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c111, c011, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c011, c010, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c000, c010, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c100, c110, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c101, c111, thickness, thickness, r, g, b, a);
        draw3DCylinder(entry, vc, c001, c011, thickness, thickness, r, g, b, a);
    }

    private static net.minecraft.util.math.BlockPos scanOrigin = null;
    private static List<net.minecraft.util.math.BlockPos> scanOres = List.of();
    private static List<net.minecraft.util.math.BlockPos> scanStructures = List.of();
    private static long scanStartMs = 0L;
    private static long scanEndMs = 0L;

    public static void addOrbitalScan(com.pachecows.ironcraft.network.OrbitalScanPayload p) {
        scanOrigin = p.origin();
        scanOres = p.ores();
        scanStructures = p.structures();
        scanStartMs = System.currentTimeMillis();
        scanEndMs = scanStartMs + 15000L;
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.gameRenderer == null) return;

        // Check if local player needs real-time Supersonic Mach Cone or Re-Entry Plasma Shield!
        boolean hasFlightFx = false;
        com.pachecows.ironcraft.suit.SuitData playerSuit = client.player != null ? com.pachecows.ironcraft.suit.SuitHelper.getSuitData(client.player) : null;
        if (client.player != null && playerSuit != null && client.player.getAbilities().flying) {
            boolean supersonic = playerSuit.flightMode() == com.pachecows.ironcraft.suit.SuitData.FLIGHT_SUPERSONIC && client.player.getVelocity().lengthSquared() > 0.16;
            boolean reentry = client.player.getY() >= 250.0 && Math.abs(client.player.getVelocity().y) > 0.18;
            hasFlightFx = supersonic || reentry;
        }

        boolean empty;
        synchronized (EFFECTS) {
            synchronized (GANTRIES) {
                long tNow = System.currentTimeMillis();
                boolean hasGhost = ghostCenter != null && tNow < ghostEndMs;
                boolean hasScan = scanOrigin != null && tNow < scanEndMs;
                empty = EFFECTS.isEmpty() && GANTRIES.isEmpty() && !JarvisHudOverlay.isVeronicaOnline() && !hasGhost && !hasScan && !hasFlightFx;
            }
        }
        if (empty) return;

        Vec3d cam = client.gameRenderer.getCamera().getCameraPos();
        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        long now = System.currentTimeMillis();
        VertexConsumer vc = consumers.getBuffer(RenderLayers.lightning());

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        MatrixStack.Entry entry = matrices.peek();

        synchronized (EFFECTS) {
            Iterator<ActiveEffect> it = EFFECTS.iterator();
            while (it.hasNext()) {
                ActiveEffect fx = it.next();
                float p = fx.progress(now);
                if (p >= 1.0f) {
                    it.remove();
                    continue;
                }
                float fade = 1.0f - p;
                if (fx.isRocketLaunch) {
                    renderSpaceEngineersCargoRocketLaunch(entry, vc, fx.start, p);
                } else {
                    renderEffect(entry, vc, fx, p, fade);
                }
            }
        }

        // Render Avengers 1 Robotic Gantry Arms & Holographic Scanner Rings!
        synchronized (GANTRIES) {
            Iterator<ActiveGantryVisual> it = GANTRIES.iterator();
            while (it.hasNext()) {
                ActiveGantryVisual g = it.next();
                float p = (float) (now - g.startMs) / g.durationMs;
                if (p >= 1.0f) {
                    it.remove();
                    continue;
                }
                renderGantryAnimation(entry, vc, g, p);
            }
        }

        // Render 3D Multiblock Blueprint Ghost Guide when incomplete!
        if (ghostCenter != null && now < ghostEndMs && client.world != null) {
            GhostHoverInfo hovered = getLookedAtGhostBlock(client.player);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    var bp = ghostCenter.add(dx, 0, dz);
                    boolean isCorner = (dx != 0 && dz != 0);
                    var expected = switch (ghostMachineType) {
                        case 0 -> isCorner ? com.pachecows.ironcraft.registry.ModBlocks.ORBITAL_THRUSTER_VENT : com.pachecows.ironcraft.registry.ModBlocks.LAUNCH_PAD_CASING;
                        case 1 -> isCorner ? com.pachecows.ironcraft.registry.ModBlocks.PRISM_EMITTER_PILLAR : com.pachecows.ironcraft.registry.ModBlocks.ACCELERATOR_COIL;
                        default -> isCorner ? com.pachecows.ironcraft.registry.ModBlocks.GANTRY_SERVO_PYLON : com.pachecows.ironcraft.registry.ModBlocks.STARK_TITANIUM_CASING;
                    };
                    boolean ok = client.world.getBlockState(bp).isOf(expected);
                    boolean isLookedAt = hovered != null && hovered.block() == expected && !ok;
                    int gr = isLookedAt ? 224 : (ok ? 34 : (isCorner ? 245 : 56));
                    int gg = isLookedAt ? 248 : (ok ? 197 : (isCorner ? 158 : 189));
                    int gb = isLookedAt ? 255 : (ok ? 94 : (isCorner ? 11 : 248));
                    draw3DWireCube(entry, vc, bp, isLookedAt ? 0.036f : 0.022f, gr, gg, gb, ok ? 120 : 225);
                    if (!ok) {
                        draw3DRing(entry, vc, new Vec3d(bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5), new Vec3d(0, 1, 0), 0.36f, 0.06f, gr, gg, gb, 190);
                    }
                }
            }
        }

        // Render Veronica Orbital Deep-Scan 3D Radar Dome & Glowing Ore/Structure Waypoints!
        if (scanOrigin != null && now < scanEndMs) {
            float sweep = Math.min(1.0f, (now - scanStartMs) / 2200.0f);
            if (sweep < 1.0f) {
                draw3DRing(entry, vc, Vec3d.ofCenter(scanOrigin).add(0, 0.5, 0), new Vec3d(0, 1, 0),
                    1.0f + sweep * 36.0f, 0.35f, 56, 189, 248, (int) (210 * (1.0f - sweep)));
            }
            for (var ore : scanOres) {
                draw3DWireCube(entry, vc, ore, 0.03f, 56, 189, 248, 220);
            }
            for (var st : scanStructures) {
                draw3DWireCube(entry, vc, st, 0.035f, 250, 204, 21, 230);
            }
        }

        // Render 3D Supersonic Mach Vapor Cone & Atmospheric Re-Entry Plasma Heat Shield!
        if (hasFlightFx && client.player != null && playerSuit != null) {
            renderSupersonicAndReentryVfx(entry, vc, client.player, playerSuit, now);
        }

        // Render Colossal Veronica Orbital Capital-Ship Satellite FIXED IN PLACE at her world launch coordinates (Overworld only)!
        boolean inOverworld = client.world.getRegistryKey().getValue().getPath().equals("overworld");
        if (JarvisHudOverlay.isVeronicaOnline() && inOverworld) {
            Vec3d base = JarvisHudOverlay.getVeronicaOrbitPos();
            Vec3d sat = new Vec3d(base.x, Math.max(base.y, 175.0), base.z);
            renderVeronicaCapitalShipSolid(matrices, consumers, sat);
        }

        matrices.pop();
        if (consumers instanceof VertexConsumerProvider.Immediate imm) {
            imm.draw(RenderLayers.lightning());
            imm.draw(IronSuitMesh.solidLayer());
            imm.draw(IronSuitMesh.emissiveLayer());
        }
    }

    /**
     * Renders a dramatic 6-second 3D liftoff animation of a Space-Engineers-style White & Dark-Charcoal
     * Auto Cargo Rocket with bulbous paneled payload fairing, 4 side boosters, and roaring orange-gold exhaust!
     */
    private static void renderSpaceEngineersCargoRocketLaunch(MatrixStack.Entry entry, VertexConsumer vc, Vec3d padBase, float p) {
        // Phase 1 (0.0 -> 0.16): Ignition rumble on the pad; Phase 2 (0.16 -> 1.0): Accelerating ascent into orbit!
        double altitude = p < 0.16f ? 0.0 : Math.pow((p - 0.16f) / 0.84f, 2.35) * 145.0;
        double jitterX = p < 0.28f ? Math.sin(p * 260.0) * 0.08 * (1.0 - p / 0.28) : 0.0;
        double jitterZ = p < 0.28f ? Math.cos(p * 290.0) * 0.08 * (1.0 - p / 0.28) : 0.0;
        Vec3d base = padBase.add(jitterX, altitude, jitterZ);
        float alphaScale = p > 0.90f ? (1.0f - p) / 0.10f : 1.0f;
        int aSolid = Math.max(20, Math.round(250 * alphaScale));

        // 1. Expanding Ignition Smoke & Shockwave Rings on Launch Pad!
        if (p < 0.55f) {
            float rp = p / 0.55f;
            draw3DRing(entry, vc, padBase.add(0, 0.25, 0), new Vec3d(0, 1, 0),
                1.5f + rp * 11.0f, 0.55f, 226, 232, 240, Math.round(200 * (1.0f - rp)));
            draw3DRing(entry, vc, padBase.add(0, 0.55, 0), new Vec3d(0, 1, 0),
                1.0f + rp * 7.5f, 0.45f, 249, 115, 22, Math.round(220 * (1.0f - rp)));
        }

        // 2. Main Slender White & Dark-Charcoal Striped Booster Fuselage (Y = +1.0 .. +9.5)
        draw3DCylinder(entry, vc, base.add(0, 1.0, 0), base.add(0, 9.5, 0), 1.05f, 1.02f, 238, 242, 246, aSolid); // Crisp White hull
        // Dark-charcoal vertical armor stripes & stage rings
        for (int i = 0; i < 4; i++) {
            double ang = i * (Math.PI / 2.0) + Math.PI / 4.0;
            Vec3d off = new Vec3d(Math.cos(ang) * 0.92, 0, Math.sin(ang) * 0.92);
            draw3DCylinder(entry, vc, base.add(off).add(0, 2.2, 0), base.add(off).add(0, 8.8, 0), 0.24f, 0.24f, 30, 35, 42, aSolid);
        }
        draw3DRing(entry, vc, base.add(0, 3.2, 0), new Vec3d(0, 1, 0), 1.12f, 0.22f, 45, 52, 62, aSolid);
        draw3DRing(entry, vc, base.add(0, 6.2, 0), new Vec3d(0, 1, 0), 1.12f, 0.22f, 45, 52, 62, aSolid);
        draw3DRing(entry, vc, base.add(0, 9.3, 0), new Vec3d(0, 1, 0), 1.18f, 0.28f, 148, 163, 184, aSolid); // Stage collar

        // 3. Bulbous Iconic White & Dark-Charcoal Paneled Payload Fairing Nosecone (Y = +9.5 .. +14.8)
        draw3DCylinder(entry, vc, base.add(0, 9.4, 0), base.add(0, 10.6, 0), 1.08f, 1.55f, 40, 46, 54, aSolid);   // Lower fairing flare
        draw3DCylinder(entry, vc, base.add(0, 10.6, 0), base.add(0, 13.0, 0), 1.58f, 1.52f, 241, 245, 249, aSolid); // White bulbous fairing
        draw3DCylinder(entry, vc, base.add(0, 13.0, 0), base.add(0, 14.6, 0), 1.52f, 0.55f, 34, 40, 48, aSolid);    // Charcoal nose cap
        draw3DSphere(entry, vc, base.add(0, 14.5, 0), 0.55f, 34, 40, 48, aSolid);                                   // Rounded nose tip
        // Dark-charcoal accent panels on the white bulbous payload fairing (matching the image!)
        for (int i = 0; i < 4; i++) {
            double ang = i * (Math.PI / 2.0);
            Vec3d pOff = new Vec3d(Math.cos(ang) * 1.48, 0, Math.sin(ang) * 1.48);
            draw3DCylinder(entry, vc, base.add(pOff).add(0, 10.5, 0), base.add(pOff).add(0, 12.9, 0), 0.36f, 0.32f, 32, 38, 46, aSolid);
        }

        // 4. 4 Side-Mounted Booster Pods + Fiery Orange-Gold Engine Nozzles!
        for (int i = 0; i < 4; i++) {
            double ang = i * (Math.PI / 2.0);
            Vec3d bOff = new Vec3d(Math.cos(ang) * 1.32, 0, Math.sin(ang) * 1.32);
            // Side booster body (white + dark collar)
            draw3DCylinder(entry, vc, base.add(bOff).add(0, 0.7, 0), base.add(bOff).add(0, 3.6, 0), 0.44f, 0.36f, 226, 232, 240, aSolid);
            draw3DCylinder(entry, vc, base.add(bOff).add(0, 3.6, 0), base.add(bOff).add(0, 4.3, 0), 0.36f, 0.08f, 35, 42, 52, aSolid);
            // Glowing fiery orange-red thruster nozzle bell at bottom of each booster
            draw3DCylinder(entry, vc, base.add(bOff).add(0, 0.0, 0), base.add(bOff).add(0, 0.75, 0), 0.42f, 0.28f, 234, 88, 12, aSolid);
            // Individual roaring thruster flame jet
            double flameLen = 2.8 + Math.sin(p * 180.0 + i) * 0.65 + (p > 0.16f ? 2.5 : 0.0);
            draw3DCylinder(entry, vc, base.add(bOff).add(0, -flameLen, 0), base.add(bOff).add(0, 0.1, 0), 0.06f, 0.38f, 251, 146, 60, Math.round(230 * alphaScale));
        }

        // 5. Central Main Engine Fiery Plasma Exhaust Plume!
        double mainFlame = 4.5 + Math.sin(p * 210.0) * 0.9 + (p > 0.16f ? 5.0 : 0.0);
        draw3DCylinder(entry, vc, base.add(0, -mainFlame, 0), base.add(0, 1.0, 0), 0.12f, 0.95f, 249, 115, 22, Math.round(215 * alphaScale));
        draw3DCylinder(entry, vc, base.add(0, -mainFlame * 0.65, 0), base.add(0, 1.0, 0), 0.08f, 0.55f, 254, 240, 138, Math.round(240 * alphaScale));
    }

    /**
     * Renders a 3D translucent Supersonic Mach Vapor Cone + wingtip contrails, and an orange-gold
     * Atmospheric Re-Entry Plasma Heat Shield when crossing upper atmosphere / Low Earth Orbit!
     */
    private static void renderSupersonicAndReentryVfx(MatrixStack.Entry entry, VertexConsumer vc,
                                                      net.minecraft.entity.player.PlayerEntity player,
                                                      com.pachecows.ironcraft.suit.SuitData suit, long now) {
        Vec3d vel = player.getVelocity();
        if (vel.lengthSquared() < 0.04) return;
        Vec3d dir = vel.normalize();
        Vec3d center = player.getEntityPos().add(0, 0.95, 0);
        Vec3d up = Math.abs(dir.y) < 0.9 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
        Vec3d right = dir.crossProduct(up).normalize();
        double pulse = 0.85 + 0.15 * Math.sin(now * 0.03);

        // 1. Supersonic Mach Vapor Cone & Wingtip Contrails
        if (suit.flightMode() == com.pachecows.ironcraft.suit.SuitData.FLIGHT_SUPERSONIC && vel.lengthSquared() > 0.16) {
            Vec3d coneFront = center.add(dir.multiply(0.55));
            Vec3d coneBack = center.subtract(dir.multiply(1.35));
            draw3DCylinder(entry, vc, coneFront, coneBack, 0.12f, (float) (1.65 * pulse), 224, 242, 254, 78);
            draw3DRing(entry, vc, center.subtract(dir.multiply(0.55)), dir, (float) (1.15 * pulse), 0.12f, 255, 255, 255, 130);
            // Twin wingtip vapor contrails
            Vec3d lWing = center.add(right.multiply(-0.75)).subtract(dir.multiply(0.2));
            Vec3d rWing = center.add(right.multiply(0.75)).subtract(dir.multiply(0.2));
            draw3DCylinder(entry, vc, lWing, lWing.subtract(dir.multiply(3.2)), 0.07f, 0.01f, 224, 242, 254, 115);
            draw3DCylinder(entry, vc, rWing, rWing.subtract(dir.multiply(3.2)), 0.07f, 0.01f, 224, 242, 254, 115);
        }

        // 2. Atmospheric Re-Entry Orange-Gold Plasma Heat Shield!
        if (player.getY() >= 250.0 && Math.abs(vel.y) > 0.18) {
            Vec3d bowFront = center.add(dir.multiply(1.15));
            Vec3d bowMid = center.add(dir.multiply(0.25));
            Vec3d bowTail = center.subtract(dir.multiply(1.55));
            draw3DCylinder(entry, vc, bowFront, bowMid, 0.25f, (float) (1.25 * pulse), 255, 237, 160, 165);
            draw3DCylinder(entry, vc, bowMid, bowTail, (float) (1.25 * pulse), (float) (1.85 * pulse), 249, 115, 22, 110);
            draw3DRing(entry, vc, bowMid, dir, (float) (1.35 * pulse), 0.16f, 251, 146, 60, 175);
        }
    }

    /**
     * Renders sleek 3D golden-white tapered repulsor flame cones shooting from the suit's boots and palms during flight!
     */
    private static void renderFlightThrusterCones(MatrixStack.Entry entry, VertexConsumer vc,
                                                  net.minecraft.entity.player.PlayerEntity player,
                                                  com.pachecows.ironcraft.suit.SuitData suit, long now) {
        int mode = Math.floorMod(suit.flightMode(), 3);
        if (player.isSprinting() && mode == com.pachecows.ironcraft.suit.SuitData.FLIGHT_NORMAL) {
            mode = com.pachecows.ironcraft.suit.SuitData.FLIGHT_FAST;
        }
        Vec3d pos = player.getEntityPos();
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d right = look.crossProduct(new Vec3d(0, 1, 0));
        if (right.lengthSquared() < 0.01) right = new Vec3d(1, 0, 0);
        else right = right.normalize();

        double flicker = 0.88 + 0.16 * Math.sin(now * 0.045);
        boolean horizontal = (mode == com.pachecows.ironcraft.suit.SuitData.FLIGHT_FAST || mode == com.pachecows.ironcraft.suit.SuitData.FLIGHT_SUPERSONIC);

        if (horizontal) {
            double bootLen = (mode == com.pachecows.ironcraft.suit.SuitData.FLIGHT_SUPERSONIC ? 2.4 : 1.55) * flicker;
            double handLen = (mode == com.pachecows.ironcraft.suit.SuitData.FLIGHT_SUPERSONIC ? 1.4 : 1.05) * flicker;
            Vec3d back = look.multiply(-1.0);
            Vec3d bootCenter = pos.add(0, 0.85, 0).add(back.multiply(0.95));
            // Dual Boot Jet Cones
            draw3DCylinder(entry, vc, bootCenter.add(right.multiply(0.18)), bootCenter.add(right.multiply(0.18)).add(back.multiply(bootLen)), 0.16f, 0.02f, 253, 224, 71, 215);
            draw3DCylinder(entry, vc, bootCenter.add(right.multiply(-0.18)), bootCenter.add(right.multiply(-0.18)).add(back.multiply(bootLen)), 0.16f, 0.02f, 253, 224, 71, 215);
            draw3DCylinder(entry, vc, bootCenter.add(right.multiply(0.18)), bootCenter.add(right.multiply(0.18)).add(back.multiply(bootLen * 0.65)), 0.09f, 0.01f, 255, 255, 255, 240);
            draw3DCylinder(entry, vc, bootCenter.add(right.multiply(-0.18)), bootCenter.add(right.multiply(-0.18)).add(back.multiply(bootLen * 0.65)), 0.09f, 0.01f, 255, 255, 255, 240);
            // Swept-Back Hand Stabilizer Cones
            Vec3d handBase = pos.add(0, 0.92, 0).add(back.multiply(0.22));
            draw3DCylinder(entry, vc, handBase.add(right.multiply(-0.46)), handBase.add(right.multiply(-0.46)).add(back.multiply(handLen)), 0.12f, 0.02f, 253, 224, 71, 195);
            if (mode == com.pachecows.ironcraft.suit.SuitData.FLIGHT_FAST) {
                draw3DCylinder(entry, vc, handBase.add(right.multiply(0.46)), handBase.add(right.multiply(0.46)).add(back.multiply(handLen)), 0.12f, 0.02f, 253, 224, 71, 195);
            }
        } else {
            // Upright Hover Pose: Downward Boot & Outward Palm Repulsor Flame Cones!
            double bLen = 1.05 * flicker;
            double hLen = 0.78 * flicker;
            Vec3d down = new Vec3d(0, -1, 0);
            draw3DCylinder(entry, vc, pos.add(right.multiply(0.18)).add(0, 0.08, 0), pos.add(right.multiply(0.18)).add(0, 0.08 - bLen, 0), 0.15f, 0.02f, 253, 224, 71, 210);
            draw3DCylinder(entry, vc, pos.add(right.multiply(-0.18)).add(0, 0.18, 0), pos.add(right.multiply(-0.18)).add(0, 0.18 - bLen * 0.85, 0), 0.15f, 0.02f, 253, 224, 71, 210);
            // Outward Hand Stabilizer Cones (angled outward & down!)
            Vec3d rPalm = pos.add(right.multiply(0.58)).add(0, 0.82, 0);
            Vec3d lPalm = pos.add(right.multiply(-0.58)).add(0, 0.82, 0);
            Vec3d rDir = right.multiply(0.48).add(down.multiply(0.88)).normalize();
            Vec3d lDir = right.multiply(-0.48).add(down.multiply(0.88)).normalize();
            draw3DCylinder(entry, vc, rPalm, rPalm.add(rDir.multiply(hLen)), 0.11f, 0.02f, 253, 224, 71, 195);
            draw3DCylinder(entry, vc, lPalm, lPalm.add(lDir.multiply(hLen)), 0.11f, 0.02f, 253, 224, 71, 195);
        }
    }

    /**
     * Renders Veronica as an opaque, shaded 3D Capital-Ship Satellite FIXED in world space
     * (using IronSuitMesh solid & emissive layers so it never washes out into an additive white silhouette!).
     */
    private static void renderVeronicaCapitalShipSolid(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d sat) {
        int full = net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE;
        matrices.push();
        matrices.translate(sat.x, sat.y, sat.z);
        matrices.scale(16.0f, 16.0f, 16.0f); // IronSuitMesh uses 1/16th block units; scaling by 16x renders 1 unit = 1 block!
        MatrixStack.Entry e = matrices.peek();

        // 1. Opaque Shaded Armored Hull (White-Silver, Dark-Slate, Gold Hazard Stripes & Stark Red Trim)
        VertexConsumer solid = consumers.getBuffer(IronSuitMesh.solidLayer());
        // Main fuselage (40 blocks long along Z: -20 stern to +20 bow)
        IronSuitMesh.octPrismZ(e, solid, 0f, 0f, -18f, 10f, 4.2f, 0xCBD5E1, full);
        // Pointed armored bow prow
        IronSuitMesh.frustum(e, solid, -0.7f, -0.7f, 0.7f, 0.7f, -3.6f, -3.2f, 3.6f, 3.2f, 10f, 22f, 0x94A3B8, 255, full);
        // Dark-slate upper flight deck spine
        IronSuitMesh.box(e, solid, -2.6f, 2.2f, -15f, 2.6f, 3.8f, 15f, 0x334155, 255, full);
        // Gold deck hazard stripes
        for (int z = -10; z <= 12; z += 5) {
            IronSuitMesh.box(e, solid, -2.75f, 3.65f, z - 0.6f, 2.75f, 3.95f, z + 0.6f, 0xEAB308, 255, full);
        }
        // Wide Mid-Ship Armored Hangar Wings (Left & Right) + Dark-Slate Engine Pods
        IronSuitMesh.box(e, solid, -13.5f, -1.6f, -10.0f, 13.5f, 1.4f, -3.5f, 0x94A3B8, 255, full);
        IronSuitMesh.box(e, solid, -16.5f, -2.2f, -12.0f, -11.5f, 1.8f, -1.5f, 0x334155, 255, full);
        IronSuitMesh.box(e, solid, 11.5f, -2.2f, -12.0f, 16.5f, 1.8f, -1.5f, 0x334155, 255, full);
        IronSuitMesh.box(e, solid, -14.2f, 1.4f, -9.2f, -12.2f, 2.1f, -4.0f, 0xB21818, 255, full);
        IronSuitMesh.box(e, solid, 12.2f, 1.4f, -9.2f, 14.2f, 2.1f, -4.0f, 0xB21818, 255, full);
        // Elevated Rear Command Bridge Tower + Twin Radar Wings
        IronSuitMesh.box(e, solid, -2.8f, 3.6f, -17.0f, 2.8f, 9.2f, -11.5f, 0xCBD5E1, 255, full);
        IronSuitMesh.box(e, solid, -8.5f, 7.2f, -16.2f, 8.5f, 8.6f, -14.2f, 0x475569, 255, full);
        // Underslung Dark-Slate Drop-Pod Bay Housing
        IronSuitMesh.octPrismY(e, solid, 0f, 2.0f, -5.2f, -2.4f, 3.2f, 0x1E293B, full);

        // 2. Glowing Emissive Accents (Cyan Bridge Window, Ion Thrusters, Amber Drop-Pod Core)
        VertexConsumer em = consumers.getBuffer(IronSuitMesh.emissiveLayer());
        // Bridge viewport
        IronSuitMesh.box(e, em, -2.4f, 6.8f, -11.6f, 2.4f, 8.2f, -11.2f, 0x38BDF8, 255, full);
        // Twin stern ion thrusters + wing pod thrusters
        IronSuitMesh.octPrismZ(e, em, -2.8f, 0f, -20.2f, -18.0f, 1.8f, 0x38BDF8, full);
        IronSuitMesh.octPrismZ(e, em, 2.8f, 0f, -20.2f, -18.0f, 1.8f, 0x38BDF8, full);
        IronSuitMesh.octPrismZ(e, em, -14.0f, -0.2f, -13.5f, -12.0f, 1.1f, 0x22D3EE, full);
        IronSuitMesh.octPrismZ(e, em, 14.0f, -0.2f, -13.5f, -12.0f, 1.1f, 0x22D3EE, full);
        // Underslung Amber Veronica Drop-Pod Beacon
        IronSuitMesh.octPrismY(e, em, 0f, 2.0f, -5.8f, -4.8f, 2.1f, 0xF59E0B, full);

        matrices.pop();
    }

    private static void renderGantryAnimation(MatrixStack.Entry entry, VertexConsumer vc, ActiveGantryVisual g, float p) {
        int r = (g.color >> 16) & 0xFF, gr = (g.color >> 8) & 0xFF, b = g.color & 0xFF;
        float fade = p > 0.85f ? (1.0f - p) / 0.15f : 1.0f;

        // 1. Sweeping holographic scanner ring moving up (equip) or down (unequip)
        float scanY = g.equipping ? (0.15f + p * 1.9f) : (2.05f - p * 1.9f);
        Vec3d ringCenter = g.playerPos.add(0, scanY, 0);
        draw3DRing(entry, vc, ringCenter, new Vec3d(0, 1, 0), 0.95f, 0.08f, r, gr, b, (int) (220 * fade));
        draw3DRing(entry, vc, g.playerPos.add(0, 0.08, 0), new Vec3d(0, 1, 0), 1.35f, 0.07f, r, gr, b, (int) (160 * fade));

        // 2. Four articulated Avengers 1 robotic gantry arms converging from platform corners!
        double[][] corners = {{-1.4, -1.4}, {1.4, -1.4}, {-1.4, 1.4}, {1.4, 1.4}};
        float reach = (float) Math.sin(p * Math.PI); // Extends inward then retracts cleanly
        for (int i = 0; i < 4; i++) {
            Vec3d base = g.playerPos.add(corners[i][0], 0.05, corners[i][1]);
            Vec3d elbow = g.playerPos.add(corners[i][0] * 0.72, 1.4 + (i % 2) * 0.45, corners[i][1] * 0.72);
            Vec3d target = g.playerPos.add(corners[i][0] * (0.45 - 0.25 * reach), scanY, corners[i][1] * (0.45 - 0.25 * reach));
            // Metallic arm segments
            draw3DCylinder(entry, vc, base, elbow, 0.08f, 0.06f, 160, 180, 200, (int) (230 * fade));
            draw3DCylinder(entry, vc, elbow, target, 0.06f, 0.04f, 200, 220, 240, (int) (230 * fade));
            // Glowing servo laser tip
            draw3DSphere(entry, vc, target, 0.11f, r, gr, b, (int) (240 * fade));
        }

        // 3. Energy tether beam transporting armor pieces between Stand and Player
        if (g.playerPos.squaredDistanceTo(g.standPos) > 0.5) {
            Vec3d from = g.equipping ? g.standPos : g.playerPos.add(0, 1.1, 0);
            Vec3d to = g.equipping ? g.playerPos.add(0, 1.1, 0) : g.standPos;
            draw3DCylinder(entry, vc, from, to, 0.05f, 0.05f, r, gr, b, (int) (140 * fade));
            Vec3d pulse = from.lerp(to, (p * 4.0f) % 1.0f);
            draw3DSphere(entry, vc, pulse, 0.24f, 224, 242, 254, (int) (230 * fade));
        }
    }

    private static void renderEffect(MatrixStack.Entry entry, VertexConsumer vc, ActiveEffect fx, float p, float fade) {
        int r = (fx.color >> 16) & 0xFF;
        int g = (fx.color >> 8) & 0xFF;
        int b = fx.color & 0xFF;

        switch (fx.weapon) {
            case REPULSOR -> {
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.06f * fade, 0.06f * fade, 255, 255, 255, (int) (240 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.16f * fade, 0.22f * fade, r, g, b, (int) (130 * fade));
                draw3DRing(entry, vc, fx.end, fx.end.subtract(fx.start), 0.25f + p * 1.1f, 0.09f, r, g, b, (int) (200 * fade));
            }
            case UNIBEAM -> {
                float w = (0.38f + 0.10f * (float) Math.sin(p * 26.0)) * (0.45f + 0.55f * fade);
                draw3DCylinder(entry, vc, fx.start, fx.end, w * 0.42f, w * 0.48f, 255, 255, 255, (int) (250 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, w, w * 1.15f, r, g, b, (int) (165 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, w * 1.6f, w * 1.8f, r, g, b, (int) (55 * fade));
                Vec3d dir = fx.end.subtract(fx.start);
                double len = dir.length();
                Vec3d nd = dir.normalize();
                Vec3d up = Math.abs(nd.y) < 0.9 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
                Vec3d u = nd.crossProduct(up).normalize();
                Vec3d v = nd.crossProduct(u).normalize();
                // Spiraling Volumetric Double-Helix Plasma Ribbons along the Unibeam!
                int steps = Math.min(28, Math.max(8, (int) (len * 1.4)));
                Vec3d prevA = null, prevB = null;
                for (int i = 0; i <= steps; i++) {
                    double frac = (double) i / steps;
                    double ang = frac * len * 1.15 - p * 18.0;
                    double rad = w * 1.35;
                    Vec3d center = fx.start.add(nd.multiply(frac * len));
                    Vec3d ptA = center.add(u.multiply(Math.cos(ang) * rad)).add(v.multiply(Math.sin(ang) * rad));
                    Vec3d ptB = center.add(u.multiply(-Math.cos(ang) * rad)).add(v.multiply(-Math.sin(ang) * rad));
                    if (prevA != null) {
                        draw3DCylinder(entry, vc, prevA, ptA, 0.055f * fade, 0.055f * fade, 255, 255, 255, (int) (200 * fade));
                        draw3DCylinder(entry, vc, prevB, ptB, 0.055f * fade, 0.055f * fade, r, g, b, (int) (210 * fade));
                    }
                    prevA = ptA;
                    prevB = ptB;
                }
                for (double d = 2.0; d < len; d += 4.5) {
                    Vec3d ringPos = fx.start.add(nd.multiply(d));
                    draw3DRing(entry, vc, ringPos, dir, 0.7f + 0.35f * p, 0.13f, r, g, b, (int) (175 * fade));
                }
            }
            case MICRO_MISSILES, TANK_BUSTER -> {
                boolean heavy = fx.weapon == SuitWeapon.TANK_BUSTER;
                if (fx.start.squaredDistanceTo(fx.end) < 0.01) {
                    // Realistic Multi-Stage 3D Explosion (Flash, Mach Shockwave, Rising Fireball, Shrapnel Arcs, Smoke Cap!)
                    drawRealisticExplosion(entry, vc, fx.end, heavy ? 5.8f : 3.8f, p, fade, heavy);
                } else {
                    // Pure sculpted physical 3D flying rocket (NO beam!)
                    Vec3d cur = fx.start.lerp(fx.end, p);
                    Vec3d dir = fx.end.subtract(fx.start).normalize();
                    Vec3d up = Math.abs(dir.y) < 0.9 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
                    Vec3d u = dir.crossProduct(up).normalize();
                    Vec3d v = dir.crossProduct(u).normalize();

                    float rad = heavy ? 0.19f : 0.12f;
                    Vec3d noseTip = cur.add(dir.multiply(heavy ? 0.85 : 0.55));
                    Vec3d bodyFront = cur.add(dir.multiply(heavy ? 0.35 : 0.20));
                    Vec3d tail = cur.subtract(dir.multiply(heavy ? 0.75 : 0.45));
                    Vec3d flameTip = tail.subtract(dir.multiply((heavy ? 1.4 : 0.95) + 0.25 * Math.sin(p * 60.0)));

                    // Red pointed warhead nose cone + metallic fuselage
                    draw3DCylinder(entry, vc, bodyFront, noseTip, rad, 0.01f, 220, 45, 35, 255);
                    draw3DCylinder(entry, vc, tail, bodyFront, rad, rad, 215, 225, 235, 255);
                    // 4 Sculpted Tail Stabilizer Fins
                    float finSpan = rad * 2.2f;
                    Vec3d finFront = tail.add(dir.multiply(heavy ? 0.35 : 0.22));
                    quad(entry, vc, finFront, tail.add(u.multiply(finSpan)), tail.subtract(u.multiply(finSpan)), finFront, 140, 155, 170, 255);
                    quad(entry, vc, finFront, tail.add(v.multiply(finSpan)), tail.subtract(v.multiply(finSpan)), finFront, 140, 155, 170, 255);
                    // Compact flickering fiery rocket exhaust plume (short cone, never a beam!)
                    draw3DCylinder(entry, vc, flameTip, tail, 0.02f, rad * 1.25f, 255, 145, 25, 225);
                    draw3DCylinder(entry, vc, tail.subtract(dir.multiply(0.45)), tail, 0.03f, rad * 0.75f, 255, 250, 210, 250);
                }
            }
            case WRIST_LASER -> {
                // Animated sweeping crimson-orange twin-core 3D laser beam!
                Vec3d forward = fx.end.subtract(fx.start);
                double dist = forward.length();
                Vec3d dir = forward.normalize();
                Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
                double sweepAngle = -0.52 + p * 1.04; // Smooth live sweep from left to right!
                for (int trail = 0; trail < 3; trail++) {
                    double ang = sweepAngle - trail * 0.11;
                    float tf = fade * (1.0f - trail * 0.28f);
                    Vec3d rayEnd = fx.start.add(dir.add(right.multiply(ang)).normalize().multiply(dist));
                    draw3DCylinder(entry, vc, fx.start, rayEnd, 0.055f * tf, 0.055f * tf, 255, 245, 220, (int) (250 * tf));
                    draw3DCylinder(entry, vc, fx.start, rayEnd, 0.17f * tf, 0.22f * tf, 255, 30, 15, (int) (160 * tf));
                    if (trail == 0) {
                        draw3DSphere(entry, vc, rayEnd, 0.45f * fade, 255, 90, 25, (int) (210 * fade));
                    }
                }
            }
            case ENERGY_BLADE -> {
                Vec3d dir = fx.end.subtract(fx.start).normalize();
                Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
                int segs = 14;
                float radius = 2.9f + p * 0.7f;
                for (int i = 0; i < segs; i++) {
                    double a1 = -1.25 + (2.5 * i / segs);
                    double a2 = -1.25 + (2.5 * (i + 1) / segs);
                    Vec3d p1 = fx.start.add(dir.multiply(Math.cos(a1) * radius)).add(right.multiply(Math.sin(a1) * radius));
                    Vec3d p2 = fx.start.add(dir.multiply(Math.cos(a2) * radius)).add(right.multiply(Math.sin(a2) * radius));
                    draw3DCylinder(entry, vc, p1, p2, 0.18f * fade, 0.18f * fade, r, g, b, (int) (190 * fade));
                    draw3DCylinder(entry, vc, p1, p2, 0.07f * fade, 0.07f * fade, 255, 255, 255, (int) (250 * fade));
                }
            }
            case EMP_PULSE -> {
                float rad = 0.8f + p * 9.0f;
                draw3DSphere(entry, vc, fx.start, rad, 56, 189, 248, (int) (110 * fade));
                draw3DRing(entry, vc, fx.start, new Vec3d(0, 1, 0), rad, 0.24f, 224, 242, 254, (int) (220 * fade));
                draw3DRing(entry, vc, fx.start, new Vec3d(1, 0, 0), rad * 0.85f, 0.15f, 56, 189, 248, (int) (150 * fade));
            }
            case CRYO_BEAM -> {
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.09f * fade, 0.12f * fade, 224, 247, 255, (int) (240 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.22f * fade, 0.28f * fade, 96, 210, 255, (int) (135 * fade));
                draw3DSphere(entry, vc, fx.end, 0.5f + p * 1.3f, 160, 235, 255, (int) (150 * fade));
            }
            case SONIC_DISRUPTOR -> {
                Vec3d dir = fx.end.subtract(fx.start);
                for (int i = 0; i < 6; i++) {
                    float t = Math.min(1.0f, p * 1.45f - i * 0.11f);
                    if (t <= 0) continue;
                    Vec3d ringPos = fx.start.lerp(fx.end, t);
                    float rad = 0.45f + t * 2.6f;
                    draw3DRing(entry, vc, ringPos, dir, rad, 0.17f, 125, 211, 252, (int) (210 * fade));
                }
            }
            case PLASMA_CANNON -> {
                // Massive converging 3D plasma cylinder + giant impact plasma nova
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.24f * fade, 0.34f * fade, 255, 255, 255, (int) (240 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.50f * fade, 0.72f * fade, r, g, b, (int) (155 * fade));
                float novaR = 0.8f + p * 4.2f;
                draw3DSphere(entry, vc, fx.end, novaR, r, g, b, (int) (150 * fade));
                draw3DSphere(entry, vc, fx.end, novaR * 0.55f, 255, 255, 255, (int) (210 * fade));
                draw3DRing(entry, vc, fx.end, new Vec3d(0, 1, 0), novaR * 1.3f, 0.22f, r, g, b, (int) (200 * fade));
            }
            case SHOULDER_MINIGUN -> {
                // Multi-tracer golden kinetic burst + spinning muzzle flash cone!
                Vec3d dir = fx.end.subtract(fx.start).normalize();
                Vec3d muzzleTip = fx.start.add(dir.multiply(1.2));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.045f * fade, 0.035f * fade, 255, 250, 210, (int) (255 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.11f * fade, 0.07f * fade, 251, 180, 30, (int) (170 * fade));
                draw3DCylinder(entry, vc, fx.start, muzzleTip, 0.28f * fade, 0.02f, 255, 190, 60, (int) (220 * fade));
                draw3DRing(entry, vc, fx.start.add(dir.multiply(0.35)), dir, 0.35f * fade, 0.09f, 255, 220, 100, (int) (230 * fade));
            }
            case ORBITAL_STRIKE -> {
                // Massive Veronica sky-to-ground 3D satellite laser pillar!
                float colW = (1.1f + 0.25f * (float) Math.sin(p * 30.0)) * (0.35f + 0.65f * fade);
                draw3DCylinder(entry, vc, fx.start, fx.end, colW * 0.45f, colW * 0.55f, 255, 255, 255, (int) (250 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, colW, colW * 1.25f, r, g, b, (int) (170 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, colW * 1.9f, colW * 2.2f, r, g, b, (int) (65 * fade));
                // Ground shockwave rings & realistic thermal fireball!
                drawRealisticExplosion(entry, vc, fx.end, 7.0f, p, fade, true);
                for (int i = 0; i < 4; i++) {
                    float rt = Math.min(1.0f, p * 1.5f - i * 0.15f);
                    if (rt > 0) {
                        draw3DRing(entry, vc, fx.end.add(0, 0.3 + i * 0.8, 0), new Vec3d(0, 1, 0),
                            1.0f + rt * 7.5f, 0.28f, 224, 242, 254, (int) (200 * fade));
                    }
                }
            }
            case ARC_WHIP_LASH -> {
                // Undulating 3D Electrified Plasma Arc Whip!
                Vec3d dir = fx.end.subtract(fx.start);
                Vec3d up = new Vec3d(0, 1, 0);
                Vec3d side = dir.normalize().crossProduct(up).normalize();
                int segs = 12;
                Vec3d prev = fx.start;
                for (int i = 1; i <= segs; i++) {
                    float t = (float) i / segs;
                    double wave = Math.sin(t * 14.0 + p * 28.0) * 0.55 * (1.0 - Math.abs(t - 0.5));
                    Vec3d cur = fx.start.lerp(fx.end, t).add(side.multiply(wave));
                    draw3DCylinder(entry, vc, prev, cur, 0.05f * fade, 0.05f * fade, 255, 255, 255, (int) (250 * fade));
                    draw3DCylinder(entry, vc, prev, cur, 0.15f * fade, 0.15f * fade, 56, 189, 248, (int) (165 * fade));
                    prev = cur;
                }
            }
            case TEN_RINGS_BEAM -> {
                // Cosmic Makluan Ten Rings Beam + 10 Glowing Golden Orbiting Rings!
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.18f * fade, 0.25f * fade, 255, 245, 220, (int) (245 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.42f * fade, 0.58f * fade, 192, 132, 252, (int) (160 * fade));
                Vec3d dir = fx.end.subtract(fx.start);
                for (int i = 1; i <= 10; i++) {
                    Vec3d rp = fx.start.lerp(fx.end, i / 11.0);
                    draw3DRing(entry, vc, rp, dir, 0.55f + (i % 3) * 0.2f, 0.11f, 250, 204, 21, (int) (220 * fade));
                }
            }
            case FLAMETHROWER -> {
                // Scorching widening 3D flame cone!
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.12f * fade, 1.25f * fade, 255, 110, 20, (int) (175 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.06f * fade, 0.65f * fade, 255, 230, 110, (int) (220 * fade));
            }
            case REPULSOR_SHOTGUN -> {
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.08f * fade, 0.12f * fade, 255, 255, 255, (int) (240 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.18f * fade, 0.28f * fade, r, g, b, (int) (140 * fade));
            }
            case CLUSTER_BOMB -> {
                Vec3d cur = fx.start.lerp(fx.end, p);
                draw3DSphere(entry, vc, cur, 0.24f, 255, 130, 30, (int) (240 * fade));
                draw3DRing(entry, vc, cur, fx.end.subtract(fx.start), 0.38f, 0.08f, 255, 210, 80, (int) (200 * fade));
            }
            case GRAVITY_BEAM -> {
                // Purple-cyan gravity tractor tunnel + vortex sphere!
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.14f * fade, 0.65f * fade, 168, 85, 247, (int) (150 * fade));
                draw3DSphere(entry, vc, fx.end, 1.2f + p * 2.4f, 168, 85, 247, (int) (110 * fade));
                Vec3d dir = fx.end.subtract(fx.start);
                for (int i = 1; i <= 5; i++) {
                    draw3DRing(entry, vc, fx.start.lerp(fx.end, i / 5.0), dir, 0.5f + i * 0.35f, 0.10f, 56, 189, 248, (int) (190 * fade));
                }
            }
            case GAMMA_UNIBEAM -> {
                float w = (0.48f + 0.12f * (float) Math.sin(p * 30.0)) * (0.45f + 0.55f * fade);
                draw3DCylinder(entry, vc, fx.start, fx.end, w * 0.45f, w * 0.55f, 240, 255, 210, (int) (250 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, w, w * 1.25f, 34, 197, 94, (int) (175 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, w * 1.75f, w * 2.0f, 250, 204, 21, (int) (75 * fade));
            }
            case PROTON_CANNON, BIFROST_BEAM -> {
                // Colossal Proton / Bifrost Hyper-Beam!
                float w = (0.85f + 0.18f * (float) Math.sin(p * 34.0)) * (0.4f + 0.6f * fade);
                draw3DCylinder(entry, vc, fx.start, fx.end, w * 0.45f, w * 0.55f, 255, 255, 255, (int) (255 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, w, w * 1.3f, r, g, b, (int) (185 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, w * 1.9f, w * 2.3f, 192, 132, 252, (int) (70 * fade));
                Vec3d dir = fx.end.subtract(fx.start);
                double len = dir.length();
                for (double d = 2.0; d < len; d += 3.5) {
                    draw3DRing(entry, vc, fx.start.add(dir.normalize().multiply(d)), dir, 1.4f + 0.5f * p, 0.22f, 224, 242, 254, (int) (200 * fade));
                }
            }
            case VIBRANIUM_WAVE, FREEZE_NOVA, NANITE_SWARM, ANTIMATTER_NOVA, NANO_HAMMER -> {
                float novaR = 1.0f + p * (fx.weapon == SuitWeapon.ANTIMATTER_NOVA ? 14.0f : 9.0f);
                draw3DSphere(entry, vc, fx.end, novaR * 0.55f, r, g, b, (int) (120 * fade));
                draw3DRing(entry, vc, fx.end, new Vec3d(0, 1, 0), novaR, 0.25f, r, g, b, (int) (220 * fade));
                draw3DRing(entry, vc, fx.end, new Vec3d(0, 1, 0), novaR * 0.65f, 0.16f, 255, 255, 255, (int) (200 * fade));
            }
            default -> {
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.10f * fade, 0.14f * fade, 255, 255, 255, (int) (240 * fade));
                draw3DCylinder(entry, vc, fx.start, fx.end, 0.24f * fade, 0.34f * fade, r, g, b, (int) (155 * fade));
            }
        }
    }

    private static void drawRealisticExplosion(MatrixStack.Entry entry, VertexConsumer vc, Vec3d center,
                                               float maxR, float p, float fade, boolean heavy) {
        // STAGE 1: Blinding thermal flash & high-speed Mach pressure shockwave shell (0..30%)
        if (p < 0.32f) {
            float fp = p / 0.32f;
            float fFade = 1.0f - fp;
            draw3DSphere(entry, vc, center, maxR * (0.45f + fp * 0.6f), 255, 252, 230, (int) (240 * fFade));
            draw3DSphere(entry, vc, center, maxR * (0.6f + fp * 2.2f), 220, 235, 255, (int) (95 * fFade));
        }

        // Ground pressure dust & scorch shockwave ring
        float groundR = 0.7f + p * maxR * 2.1f;
        draw3DRing(entry, vc, center.add(0, 0.25, 0), new Vec3d(0, 1, 0), groundR, 0.28f * fade + 0.08f,
            255, 190, 110, (int) (185 * fade));

        // STAGE 2: Multi-lobe turbulent rising fireball (buoyant mushroom plume!)
        float rise = p * maxR * 0.75f;
        float coreR = maxR * (0.35f + 0.65f * (float) Math.sin(Math.min(1.0, p * 1.35) * Math.PI * 0.5));
        // Smooth cooling color shift: Yellow-White -> Fiery Orange -> Deep Crimson
        int fr = 255;
        int fg = (int) Math.max(45, 225 * (1.0f - p * 0.85f));
        int fb = (int) Math.max(10, 120 * (1.0f - p * 1.3f));

        // Central rising core
        draw3DSphere(entry, vc, center.add(0, rise * 0.8, 0), coreR * 0.68f, 255, Math.max(120, fg + 30), Math.max(40, fb + 40), (int) (190 * fade));
        // 5 billowing turbulent outer flame lobes
        double[][] lobes = {{0.45, 0.25, 0.0}, {-0.4, 0.35, 0.25}, {0.15, 0.55, -0.4}, {-0.25, 0.15, -0.35}, {0.0, 0.75, 0.15}};
        for (int i = 0; i < lobes.length; i++) {
            Vec3d lp = center.add(lobes[i][0] * coreR, rise * (0.5 + lobes[i][1]), lobes[i][2] * coreR);
            float lr = coreR * (0.48f + (i % 2) * 0.14f);
            draw3DSphere(entry, vc, lp, lr, fr, fg, fb, (int) (135 * fade));
        }

        // STAGE 3: Parabolic flying glowing shrapnel & burning debris arcs!
        int shards = heavy ? 20 : 14;
        for (int i = 0; i < shards; i++) {
            double yaw = (i * 2.39996) + (center.x * 0.7); // Golden-angle spread
            double elev = 0.28 + ((i * 37) % 100) / 140.0;
            double speed = maxR * (1.3 + ((i * 53) % 100) / 85.0);
            Vec3d vel = new Vec3d(Math.cos(yaw) * Math.cos(elev), Math.sin(elev) + 0.35, Math.sin(yaw) * Math.cos(elev)).multiply(speed);

            float tNow = p;
            float tTail = Math.max(0f, p - 0.11f);
            double gravity = maxR * 1.45;
            Vec3d pHead = center.add(vel.multiply(tNow)).add(0, -0.5 * gravity * tNow * tNow, 0);
            Vec3d pTail = center.add(vel.multiply(tTail)).add(0, -0.5 * gravity * tTail * tTail, 0);

            draw3DCylinder(entry, vc, pTail, pHead, 0.02f, 0.09f * fade, 255, 165, 45, (int) (235 * fade));
            draw3DSphere(entry, vc, pHead, 0.11f * fade, 255, 240, 180, (int) (250 * fade));
        }

        // STAGE 4: Rising dark charcoal mushroom smoke cap (20..100%)
        if (p > 0.20f) {
            float sp = (p - 0.20f) / 0.80f;
            float sFade = 1.0f - sp;
            Vec3d capCenter = center.add(0, maxR * (0.65f + sp * 1.1f), 0);
            draw3DSphere(entry, vc, capCenter, maxR * (0.55f + sp * 0.65f), 42, 34, 32, (int) (125 * sFade));
            draw3DSphere(entry, vc, capCenter.add(maxR * 0.3, -maxR * 0.15, maxR * 0.2), maxR * (0.4f + sp * 0.45f), 55, 42, 36, (int) (110 * sFade));
        }
    }

    // True 8-sided 3D tapered cylinder/cone!
    private static void draw3DCylinder(MatrixStack.Entry entry, VertexConsumer vc, Vec3d a, Vec3d b,
                                       float radiusA, float radiusB, int r, int g, int bl, int alpha) {
        if (alpha <= 2) return;
        Vec3d dir = b.subtract(a);
        if (dir.lengthSquared() < 0.0001) return;
        Vec3d norm = dir.normalize();
        Vec3d up = Math.abs(norm.y) < 0.9 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
        Vec3d u = norm.crossProduct(up).normalize();
        Vec3d v = norm.crossProduct(u).normalize();

        int sides = 8;
        for (int i = 0; i < sides; i++) {
            double ang1 = 2.0 * Math.PI * i / sides;
            double ang2 = 2.0 * Math.PI * (i + 1) / sides;
            Vec3d d1 = u.multiply(Math.cos(ang1)).add(v.multiply(Math.sin(ang1)));
            Vec3d d2 = u.multiply(Math.cos(ang2)).add(v.multiply(Math.sin(ang2)));

            Vec3d a1 = a.add(d1.multiply(radiusA));
            Vec3d a2 = a.add(d2.multiply(radiusA));
            Vec3d b1 = b.add(d1.multiply(radiusB));
            Vec3d b2 = b.add(d2.multiply(radiusB));

            quad(entry, vc, a1, a2, b2, b1, r, g, bl, alpha);
            quad(entry, vc, b1, b2, a2, a1, r, g, bl, alpha);
        }
    }

    private static void draw3DRing(MatrixStack.Entry entry, VertexConsumer vc, Vec3d center, Vec3d axis,
                                   float radius, float thickness, int r, int g, int b, int alpha) {
        if (alpha <= 2) return;
        Vec3d norm = axis.lengthSquared() < 0.0001 ? new Vec3d(0, 1, 0) : axis.normalize();
        Vec3d up = Math.abs(norm.y) < 0.9 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
        Vec3d u = norm.crossProduct(up).normalize();
        Vec3d v = norm.crossProduct(u).normalize();

        int segs = 18;
        for (int i = 0; i < segs; i++) {
            double a1 = 2.0 * Math.PI * i / segs;
            double a2 = 2.0 * Math.PI * (i + 1) / segs;
            Vec3d d1 = u.multiply(Math.cos(a1)).add(v.multiply(Math.sin(a1)));
            Vec3d d2 = u.multiply(Math.cos(a2)).add(v.multiply(Math.sin(a2)));
            Vec3d out1 = center.add(d1.multiply(radius + thickness));
            Vec3d out2 = center.add(d2.multiply(radius + thickness));
            Vec3d in1 = center.add(d1.multiply(Math.max(0.05f, radius - thickness)));
            Vec3d in2 = center.add(d2.multiply(Math.max(0.05f, radius - thickness)));
            quad(entry, vc, out1, out2, in2, in1, r, g, b, alpha);
            quad(entry, vc, in1, in2, out2, out1, r, g, b, alpha);
        }
    }

    private static void draw3DSphere(MatrixStack.Entry entry, VertexConsumer vc, Vec3d center,
                                     float radius, int r, int g, int b, int alpha) {
        if (alpha <= 2) return;
        int stacks = 7;
        int slices = 12;
        for (int i = 0; i < stacks; i++) {
            double lat0 = Math.PI * (-0.5 + (double) i / stacks);
            double lat1 = Math.PI * (-0.5 + (double) (i + 1) / stacks);
            double y0 = Math.sin(lat0) * radius, r0 = Math.cos(lat0) * radius;
            double y1 = Math.sin(lat1) * radius, r1 = Math.cos(lat1) * radius;
            for (int j = 0; j < slices; j++) {
                double lon0 = 2.0 * Math.PI * j / slices;
                double lon1 = 2.0 * Math.PI * (j + 1) / slices;
                Vec3d p00 = center.add(Math.cos(lon0) * r0, y0, Math.sin(lon0) * r0);
                Vec3d p01 = center.add(Math.cos(lon1) * r0, y0, Math.sin(lon1) * r0);
                Vec3d p11 = center.add(Math.cos(lon1) * r1, y1, Math.sin(lon1) * r1);
                Vec3d p10 = center.add(Math.cos(lon0) * r1, y1, Math.sin(lon0) * r1);
                quad(entry, vc, p00, p01, p11, p10, r, g, b, alpha);
            }
        }
    }

    private static void quad(MatrixStack.Entry entry, VertexConsumer vc,
                             Vec3d a, Vec3d b, Vec3d c, Vec3d d,
                             int r, int g, int bl, int alpha) {
        vc.vertex(entry, (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, alpha);
        vc.vertex(entry, (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, alpha);
        vc.vertex(entry, (float) c.x, (float) c.y, (float) c.z).color(r, g, bl, alpha);
        vc.vertex(entry, (float) d.x, (float) d.y, (float) d.z).color(r, g, bl, alpha);
    }
}
