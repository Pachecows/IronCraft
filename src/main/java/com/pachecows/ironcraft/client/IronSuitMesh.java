package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitAlloy;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitScale;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * Shared movie-accurate sculpted 3D Iron Man geometry builder using tapered 3D frustums
 * and octagonal cylindrical housings — rendered identically on both the player and Stark Armor Stands.
 */
public class IronSuitMesh {
    public static final Identifier PANEL_TEX = Identifier.of(IronCraft.MOD_ID, "textures/misc/armor_panel.png");
    private static final float S = 1.0f / 16.0f;

    public static RenderLayer solidLayer() { return RenderLayers.entityCutoutNoCull(PANEL_TEX); }
    public static RenderLayer emissiveLayer() { return RenderLayers.entityTranslucentEmissive(PANEL_TEX); }

    /**
     * Sleek 3D Tony Stark E.D.I.T.H. Tactical Aviator Sunglasses rendered on the player's face when worn as a helmet!
     */
    public static void renderEdithGlasses(MatrixStack matrices, OrderedRenderCommandQueue queue, int light) {
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        int frame = 0x94A3B8; // Brushed titanium-silver frame
        int dark = 0x1E293B;
        int lens = 0x38BDF8;  // Iconic blue-cyan E.D.I.T.H. AR lenses

        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            // Top aviator brow bar & nose bridge
            box(entry, vc, -3.9f, -5.55f, -4.65f, 3.9f, -5.15f, -4.15f, frame, 255, light);
            box(entry, vc, -0.7f, -4.85f, -4.65f, 0.7f, -4.45f, -4.15f, frame, 255, light);
            // Outer rims framing both lenses
            box(entry, vc, -3.9f, -5.2f, -4.6f, -3.55f, -3.3f, -4.15f, frame, 255, light);
            box(entry, vc, 3.55f, -5.2f, -4.6f, 3.9f, -3.3f, -4.15f, frame, 255, light);
            box(entry, vc, -3.8f, -3.55f, -4.6f, -0.75f, -3.2f, -4.15f, frame, 255, light);
            box(entry, vc, 0.75f, -3.55f, -4.6f, 3.8f, -3.2f, -4.15f, frame, 255, light);
            // Sleek titanium temple arms wrapping back to the ears
            box(entry, vc, -4.35f, -5.15f, -4.35f, -3.9f, -4.65f, 1.4f, dark, 255, light);
            box(entry, vc, 3.9f, -5.15f, -4.35f, 4.35f, -4.65f, 1.4f, dark, 255, light);
        });

        queue.submitCustom(matrices, emissiveLayer(), (entry, vc) -> {
            // Glowing translucent blue-cyan AR lenses
            box(entry, vc, -3.55f, -5.15f, -4.58f, -0.85f, -3.55f, -4.22f, lens, 175, full);
            box(entry, vc, 0.85f, -5.15f, -4.58f, 3.55f, -3.55f, -4.22f, lens, 175, full);
            // Subtle inner HUD glint highlight on lenses
            box(entry, vc, -3.2f, -4.95f, -4.62f, -2.3f, -4.55f, -4.52f, 0xE0F2FE, 210, full);
            box(entry, vc, 1.2f, -4.95f, -4.62f, 2.1f, -4.55f, -4.52f, 0xE0F2FE, 210, full);
        });
    }

    public static void renderHead(MatrixStack matrices, OrderedRenderCommandQueue queue, SuitData suit,
                                  int pri, int sec, int glow, int light) {
        int dark = 0x151B26;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        boolean hulk = suit.getScale() == SuitScale.HULKBUSTER || suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS);
        float e = hulk ? 0.6f : 0.0f;

        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            // Inner dark titanium under-helmet & neck seal
            frustum(entry, vc, -4.1f, -4.1f, 4.1f, 4.1f, -3.9f, -3.9f, 3.9f, 3.9f, -8.1f, 0.4f, dark, 255, light);

            // Aerodynamic tapered upper helmet shell (narrower at crown, sleek angled sides!)
            frustum(entry, vc,
                -3.7f - e, -3.7f - e, 3.7f + e, 3.9f + e,   // Top crown (tapered inward!)
                -4.65f - e, -4.45f - e, 4.65f + e, 4.65f + e, // Mid skull
                -8.75f - e, -4.2f, pri, 255, light);

            // Lower helmet shell tapering cleanly toward jaw
            frustum(entry, vc,
                -4.65f - e, -4.45f - e, 4.65f + e, 4.65f + e,
                -4.15f - e, -4.0f - e, 4.15f + e, 4.15f + e,
                -4.2f, -0.2f, pri, 255, light);

            // Sculpted central crown crest fin
            frustum(entry, vc, -1.2f, -3.2f, 1.2f, 3.4f, -1.9f, -3.8f, 1.9f, 4.0f, -9.25f - e, -8.5f - e, sec, 255, light);

            // Iconic Movie-Accurate Angular Gold Faceplate (broad cheekbones -> sharp tapered chin!)
            // Forehead plate
            frustum(entry, vc, -2.9f, -4.75f - e, 2.9f, -4.1f, -3.85f, -5.05f - e, 3.85f, -4.2f, -7.8f - e, -5.6f, sec, 255, light);
            // Forehead V-notch (primary red dip!)
            frustum(entry, vc, -1.6f, -4.95f - e, 1.6f, -4.3f, -0.7f, -5.12f - e, 0.7f, -4.4f, -7.95f - e, -6.3f, pri, 255, light);
            // Bold angled overhanging brow hood
            frustum(entry, vc, -4.0f, -5.2f - e, 4.0f, -4.3f, -3.6f, -5.35f - e, 3.6f, -4.4f, -6.15f, -5.25f, pri, 255, light);
            // Recessed dark eye visor cavity
            box(entry, vc, -3.5f, -5.3f, -5.08f - e, 3.5f, -4.25f, -4.5f, dark, 255, light);
            // Sculpted cheekbones -> tapered angular jaw
            frustum(entry, vc, -3.95f, -5.15f - e, 3.95f, -4.2f, -2.5f, -5.25f - e, 2.5f, -4.2f, -4.35f, -0.8f, sec, 255, light);
            // Angular sculpted chin guard
            frustum(entry, vc, -2.3f, -5.3f - e, 2.3f, -4.3f, -1.5f, -5.1f - e, 1.5f, -4.2f, -1.35f, 0.3f, pri, 255, light);
            // Recessed mouth vent slit
            box(entry, vc, -1.65f, -2.05f, -5.28f - e, 1.65f, -1.55f, -4.95f, dark, 255, light);

            // 8-Sided Circular Ear Comms Turbines (Left & Right)
            octPrismX(entry, vc, -5.25f - e, -4.45f - e, -4.0f, 0.1f, 1.65f, sec, light);
            octPrismX(entry, vc, 4.45f + e, 5.25f + e, -4.0f, 0.1f, 1.65f, sec, light);
            octPrismX(entry, vc, -5.4f - e, -5.15f - e, -4.0f, 0.1f, 1.05f, dark, light);
            octPrismX(entry, vc, 5.15f + e, 5.4f + e, -4.0f, 0.1f, 1.05f, dark, light);

            // Hulkbuster Arched Heavy Helmet Roll-Cage
            if (hulk) {
                frustum(entry, vc, -4.8f, -4.8f, 4.8f, 4.8f, -5.5f, -5.2f, 5.5f, 5.2f, -9.6f, -7.2f, sec, 255, light);
            }
        });

        queue.submitCustom(matrices, emissiveLayer(), (entry, vc) -> {
            // Slanted glowing movie-accurate Iron Man eye slits!
            box(entry, vc, -3.25f, -5.12f, -5.22f - e, -0.95f, -4.45f, -4.9f, glow, 255, full);
            box(entry, vc, 0.95f, -5.12f, -5.22f - e, 3.25f, -4.45f, -4.9f, glow, 255, full);
            box(entry, vc, -2.85f, -4.95f, -5.28f - e, -1.25f, -4.62f, -5.05f, 0xFFFFFF, 255, full);
            box(entry, vc, 1.25f, -4.95f, -5.28f - e, 2.85f, -4.62f, -5.05f, 0xFFFFFF, 255, full);
            // Glowing ear turbine rings
            octPrismX(entry, vc, -5.45f - e, -5.32f - e, -4.0f, 0.1f, 0.65f, glow, full);
            octPrismX(entry, vc, 5.32f + e, 5.45f + e, -4.0f, 0.1f, 0.65f, glow, full);
        });
    }

    public static void renderTorso(MatrixStack matrices, OrderedRenderCommandQueue queue, SuitData suit, int reactorTier,
                                   int pri, int sec, int glow, int light) {
        int dark = 0x151B26;
        int gunmetal = 0x2D3748;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        boolean hulk = suit.getScale() == SuitScale.HULKBUSTER || suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS);
        boolean nano = suit.getAlloy() == SuitAlloy.NANOTECH || suit.getAlloy() == SuitAlloy.URU_ENCHANTED
            || suit.getAlloy() == SuitAlloy.SYMBIOTE_ENDO || suit.getAlloy() == SuitAlloy.MYSTERIUM;
        boolean cosmic = suit.getAlloy() == SuitAlloy.URU_ENCHANTED || suit.getAlloy() == SuitAlloy.MYSTERIUM;
        float ch = hulk ? 0.85f : 0.0f;

        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            // Athletic V-Tapered Dark Mechanical Under-Suit
            frustum(entry, vc, -4.4f, -2.4f, 4.4f, 2.4f, -3.7f, -2.2f, 3.7f, 2.2f, -0.2f, 11.7f, dark, 255, light);

            // Bold Sculpted V-Tapered Pectoral Chest Armor (angled outward at chest, tapering to ribs!)
            frustum(entry, vc,
                -4.95f - ch, -3.55f - ch, -0.35f, -2.0f,
                -4.15f - ch * 0.5f, -3.05f - ch * 0.5f, -0.45f, -2.0f,
                0.35f, 5.3f, pri, 255, light);
            frustum(entry, vc,
                0.35f, -3.55f - ch, 4.95f + ch, -2.0f,
                0.45f, -3.05f - ch * 0.5f, 4.15f + ch * 0.5f, -2.0f,
                0.35f, 5.3f, pri, 255, light);

            // Sculpted Collarbone & Trapezius Cowl (arched around neck)
            frustum(entry, vc, -4.3f - ch, -2.85f, 4.3f + ch, 2.95f, -4.85f - ch, -3.15f, 4.85f + ch, 3.15f, -0.95f, 0.75f, sec, 255, light);

            // Segmented Tapered Athletic Abs & Oblique Rib Plates
            frustum(entry, vc, -3.15f, -3.2f - ch * 0.4f, 3.15f, -2.1f, -2.8f, -3.05f - ch * 0.4f, 2.8f, -2.1f, 5.45f, 7.1f, sec, 255, light);
            frustum(entry, vc, -2.8f, -3.08f - ch * 0.4f, 2.8f, -2.1f, -2.5f, -2.95f - ch * 0.4f, 2.5f, -2.1f, 7.3f, 8.9f, sec, 255, light);
            frustum(entry, vc, -2.5f, -2.95f - ch * 0.4f, 2.5f, -2.1f, -2.25f, -2.85f, 2.25f, -2.1f, 9.1f, 10.8f, pri, 255, light);

            // Side oblique rib vents
            frustum(entry, vc, -4.75f - ch * 0.4f, -2.55f, -3.1f, 2.55f, -4.25f, -2.35f, -2.7f, 2.35f, 5.3f, 10.7f, pri, 255, light);
            frustum(entry, vc, 3.1f, -2.55f, 4.75f + ch * 0.4f, 2.55f, 2.7f, -2.35f, 4.25f, 2.35f, 5.3f, 10.7f, pri, 255, light);

            // Hulkbuster Heavy Reinforced Chest Cage & Hydraulic Collar
            if (hulk) {
                box(entry, vc, -5.8f, -1.8f, -4.4f, -4.6f, 5.6f, -3.3f, sec, 255, light);
                box(entry, vc, 4.6f, -1.8f, -4.4f, 5.8f, 5.6f, -3.3f, sec, 255, light);
                frustum(entry, vc, -5.8f, -4.4f, 5.8f, -3.2f, -5.2f, -4.5f, 5.2f, -3.3f, -2.1f, -0.7f, sec, 255, light);
            }

            // Sculpted V-Tapered Back Armor + Mechanical Spine Vertebrae
            frustum(entry, vc, -4.6f - ch * 0.5f, 2.1f, 4.6f + ch * 0.5f, 3.25f, -3.8f, 2.1f, 3.8f, 2.95f, 0.4f, 10.9f, pri, 255, light);
            for (int seg = 0; seg < 4; seg++) {
                float sy = 1.4f + seg * 2.15f;
                frustum(entry, vc, -1.35f, 3.0f, 1.35f, 3.9f, -1.1f, 3.0f, 1.1f, 3.7f, sy, sy + 1.55f, sec, 255, light);
            }

            // Twin Angled Back Flight Thruster Nacelles & Flaring Air-Brake Wings
            frustum(entry, vc, -3.9f, 3.0f, -1.4f, 4.5f, -3.6f, 3.1f, -1.6f, 4.8f, 0.9f, 6.6f, gunmetal, 255, light);
            frustum(entry, vc, 1.4f, 3.0f, 3.9f, 4.5f, 1.6f, 3.1f, 3.6f, 4.8f, 0.9f, 6.6f, gunmetal, 255, light);
            int fMode = Math.floorMod(suit.flightMode(), 3);
            float wingSpan = suit.flightEnabled()
                ? (fMode == SuitData.FLIGHT_SUPERSONIC ? 7.4f : (fMode == SuitData.FLIGHT_FAST ? 5.2f : (nano ? 4.0f : 2.8f)))
                : (nano ? 1.8f : 0.8f);
            // Modular 3D Back Attachments: Aero Flaps / Endgame Nano-Wings / Heavy Cannon Rack / Iron Spider 4 Golden Waldoes!
            int backMode = SuitFinishManager.getBackAttachment();
            boolean isIronSpider = suit.suitName().toLowerCase(java.util.Locale.ROOT).contains("spider");
            if (backMode == SuitFinishManager.BACK_WALDOES || (backMode == SuitFinishManager.BACK_AERO && isIronSpider)) {
                // 4 Articulated Golden Iron Spider Mechanical Waldoes extending dramatically behind shoulders!
                int waldoGold = 0xEAB308;
                int waldoRed = 0xB91C1C;
                float[][] legs = {{-3.2f, 1.5f, -9.8f, -5.2f}, {3.2f, 1.5f, 9.8f, -5.2f}, {-3.2f, 4.2f, -10.5f, 2.2f}, {3.2f, 4.2f, 10.5f, 2.2f}};
                for (float[] lg : legs) {
                    float sx = lg[0], sy = lg[1], ex = lg[2], ey = lg[3];
                    float mx = (sx + ex) * 0.55f, my = Math.min(sy, ey) - 3.2f;
                    frustum(entry, vc, Math.min(sx, mx) - 0.45f, 3.6f, Math.max(sx, mx) + 0.45f, 5.4f,
                        Math.min(sx, mx) - 0.35f, 5.2f, Math.max(sx, mx) + 0.35f, 6.8f, my, sy + 0.5f, waldoGold, 255, light);
                    frustum(entry, vc, Math.min(mx, ex) - 0.35f, 5.4f, Math.max(mx, ex) + 0.35f, 6.8f,
                        ex - 0.2f, 3.2f, ex + 0.2f, 4.2f, my, ey + 2.4f, waldoRed, 255, light);
                }
            } else if (backMode == SuitFinishManager.BACK_NANO_WINGS) {
                // Sweeping Endgame Mark L / LXXXV Nano-Tech Energy Wings!
                frustum(entry, vc, -12.8f, 3.8f, -3.5f, 4.8f, -9.5f, 4.2f, -3.2f, 5.0f, -1.5f, 5.2f, pri, 255, light);
                frustum(entry, vc, 3.5f, 3.8f, 12.8f, 4.8f, 3.2f, 4.2f, 9.5f, 5.0f, -1.5f, 5.2f, pri, 255, light);
                frustum(entry, vc, -11.6f, 4.0f, -4.0f, 4.6f, -8.5f, 4.3f, -3.6f, 4.9f, 5.2f, 8.8f, sec, 255, light);
                frustum(entry, vc, 4.0f, 4.0f, 11.6f, 4.6f, 3.6f, 4.3f, 8.5f, 4.9f, 5.2f, 8.8f, sec, 255, light);
            } else if (backMode == SuitFinishManager.BACK_CANNONS) {
                // Twin Heavy Over-Shoulder Cannon Rack!
                box(entry, vc, -6.2f, -3.8f, 1.5f, -3.6f, 1.2f, 4.8f, gunmetal, 255, light);
                box(entry, vc, 3.6f, -3.8f, 1.5f, 6.2f, 1.2f, 4.8f, gunmetal, 255, light);
                octPrismZ(entry, vc, -4.9f, -2.6f, -6.2f, 1.8f, 0.95f, dark, light);
                octPrismZ(entry, vc, 4.9f, -2.6f, -6.2f, 1.8f, 0.95f, dark, light);
            } else {
                frustum(entry, vc, -3.9f - wingSpan, 3.8f, -3.4f, 4.4f, -3.5f - wingSpan * 0.65f, 3.9f, -3.2f, 4.5f, 1.2f, 5.8f, pri, 255, light);
                frustum(entry, vc, 3.4f, 3.8f, 3.9f + wingSpan, 4.4f, 3.2f, 3.9f, 3.5f + wingSpan * 0.65f, 4.5f, 1.2f, 5.8f, pri, 255, light);
            }

            // 8-Sided Recessed Arc Reactor Titanium Bezel Housing
            octPrismZ(entry, vc, 0.0f, 3.25f, -3.9f - ch, -3.1f - ch, 2.0f, gunmetal, light);
            octPrismZ(entry, vc, 0.0f, 3.25f, -4.02f - ch, -3.75f - ch, 1.65f, dark, light);

            // --- ON-SUIT 3D WEAPON 1: Pop-Up 6-Tube Micro-Missile / Tank-Buster / Cluster Pod (Slides out before firing!) ---
            float deploy = com.pachecows.ironcraft.IronCraftClient.getWeaponDeployProgress();
            float popY = (1.0f - deploy) * 2.4f;
            float slideZ = (1.0f - deploy) * 4.5f;
            if (suit.hasWeapon(SuitWeapon.MICRO_MISSILES) || suit.hasWeapon(SuitWeapon.TANK_BUSTER) || suit.hasWeapon(SuitWeapon.CLUSTER_BOMB)) {
                box(entry, vc, -4.5f, -1.6f + popY, 0.2f, -3.3f, 0.7f + popY, 1.9f, gunmetal, 255, light);
                frustum(entry, vc, -7.1f, -1.7f, -2.9f, 2.2f, -6.9f, -1.6f, -3.0f, 2.1f, -4.1f + popY, -0.7f + popY, dark, 255, light);
                box(entry, vc, -7.3f, -4.55f + popY, -1.5f, -2.75f, -3.9f + popY, 2.1f, pri, 255, light);
                box(entry, vc, -7.4f, -4.0f + popY, -1.5f, -6.85f, -0.7f + popY, 2.0f, sec, 255, light);
            }

            // --- ON-SUIT 3D WEAPON 3: Colossal Marvel vs Capcom Shoulder Proton Cannon (Extends forward when firing!) ---
            if (suit.getActiveWeapon() == SuitWeapon.PROTON_CANNON && deploy > 0.05f) {
                box(entry, vc, 3.0f, -5.2f + popY, -2.5f + slideZ, 8.2f, -0.4f + popY, 4.2f + slideZ, dark, 255, light);
                octPrismZ(entry, vc, 5.6f, -2.8f + popY, -11.5f + slideZ, -2.2f + slideZ, 1.85f, gunmetal, light);
                octPrismZ(entry, vc, 5.6f, -2.8f + popY, -8.5f + slideZ, -7.2f + slideZ, 2.2f, pri, light);
                octPrismZ(entry, vc, 5.6f, -2.8f + popY, -5.2f + slideZ, -4.0f + slideZ, 2.2f, sec, light);
            } else if (suit.hasWeapon(SuitWeapon.SHOULDER_MINIGUN)) {
                box(entry, vc, 3.3f, -2.2f, 0.5f, 4.9f, 0.7f, 2.3f, gunmetal, 255, light);
                box(entry, vc, 4.2f, -2.8f, 0.2f, 5.4f, -1.6f, 2.0f, sec, 255, light);
                box(entry, vc, 3.4f, -3.9f, -1.4f, 6.4f, -0.9f, 2.9f, dark, 255, light);
                octPrismZ(entry, vc, 6.85f, -2.35f, -0.6f, 2.2f, 1.25f, gunmetal, light);
                box(entry, vc, 5.7f, -2.8f, 0.1f, 6.3f, -1.9f, 1.4f, 0xD9A438, 255, light);
                double spin = (System.currentTimeMillis() % 10000L) * (suit.getActiveWeapon() == SuitWeapon.SHOULDER_MINIGUN ? 0.015 : 0.002);
                float cx = 4.9f, cy = -2.4f, rad = 0.78f;
                for (int i = 0; i < 6; i++) {
                    double a = spin + i * (Math.PI / 3.0);
                    float bx = cx + (float) Math.cos(a) * rad;
                    float by = cy + (float) Math.sin(a) * rad;
                    box(entry, vc, bx - 0.22f, by - 0.22f, -7.3f, bx + 0.22f, by + 0.22f, -1.3f, gunmetal, 255, light);
                }
                octPrismZ(entry, vc, 4.9f, -2.4f, -6.2f, -5.5f, 1.15f, sec, light);
                octPrismZ(entry, vc, 4.9f, -2.4f, -3.6f, -3.0f, 1.1f, pri, light);
            } else if (suit.hasWeapon(SuitWeapon.SONIC_DISRUPTOR) || suit.hasWeapon(SuitWeapon.ORBITAL_STRIKE)) {
                box(entry, vc, 3.3f, -3.2f, -1.0f, 5.8f, -0.8f, 2.5f, dark, 255, light);
                octPrismZ(entry, vc, 4.5f, -2.0f, -6.2f, -0.8f, 0.85f, gunmetal, light);
                octPrismZ(entry, vc, 4.5f, -2.0f, -4.4f, -3.2f, 1.05f, pri, light);
            }
        });

        queue.submitCustom(matrices, emissiveLayer(), (entry, vc) -> {
            // Customizable 3D Arc Reactor Chest Core Shape (Circle / Triangle / Hexagon / Broad Heartbreaker!)
            int coreShape = SuitFinishManager.getCoreShape();
            if (coreShape == SuitFinishManager.CORE_AUTO) {
                coreShape = reactorTier >= 3 ? SuitFinishManager.CORE_TRIANGLE : SuitFinishManager.CORE_CIRCLE;
            }
            if (coreShape == SuitFinishManager.CORE_TRIANGLE) {
                frustum(entry, vc, -1.55f, -4.1f - ch, 1.55f, -3.7f - ch, -0.15f, -4.1f - ch, 0.15f, -3.7f - ch, 2.0f, 4.55f, glow, 255, full);
                frustum(entry, vc, -0.95f, -4.2f - ch, 0.95f, -3.95f - ch, -0.1f, -4.2f - ch, 0.1f, -3.95f - ch, 2.35f, 3.95f, 0xFFFFFF, 255, full);
            } else if (coreShape == SuitFinishManager.CORE_HEARTBREAKER) {
                // Wide Heartbreaker RT-Class Broad Chest Unibeam Core!
                box(entry, vc, -2.35f, 2.2f, -4.15f - ch, 2.35f, 4.3f, -3.75f - ch, glow, 255, full);
                box(entry, vc, -1.55f, 2.65f, -4.25f - ch, 1.55f, 3.85f, -3.95f - ch, 0xFFFFFF, 255, full);
            } else if (coreShape == SuitFinishManager.CORE_HEXAGON) {
                octPrismZ(entry, vc, 0.0f, 3.25f, -4.15f - ch, -3.75f - ch, 1.65f, glow, full);
                box(entry, vc, -0.95f, 2.55f, -4.24f - ch, 0.95f, 3.95f, -3.95f - ch, 0xFFFFFF, 255, full);
            } else {
                octPrismZ(entry, vc, 0.0f, 3.25f, -4.12f - ch, -3.75f - ch, 1.45f, glow, full);
                octPrismZ(entry, vc, 0.0f, 3.25f, -4.22f - ch, -3.95f - ch, 0.85f, 0xFFFFFF, full);
            }
            if (nano) {
                box(entry, vc, -3.55f, 1.55f, -3.58f - ch, -2.25f, 2.0f, -3.2f, glow, 230, full);
                box(entry, vc, 2.25f, 1.55f, -3.58f - ch, 3.55f, 2.0f, -3.2f, glow, 230, full);
            }
            if (cosmic) {
                frustum(entry, vc, -5.8f, 3.9f, 5.8f, 4.5f, -4.8f, 3.9f, 4.8f, 4.5f, -4.6f, -3.6f, glow, 210, full);
            }
            if (suit.flightEnabled()) {
                int fMode = Math.floorMod(suit.flightMode(), 3);
                float plumeLen = fMode == SuitData.FLIGHT_SUPERSONIC ? 13.8f : (fMode == SuitData.FLIGHT_FAST ? 11.2f : 9.2f);
                int plumeCol = fMode == SuitData.FLIGHT_SUPERSONIC ? 0xE0F8FF : glow;
                frustum(entry, vc, -3.2f, 3.4f, -1.9f, 4.4f, -2.75f, 3.65f, -2.35f, 4.15f, 6.5f, plumeLen, plumeCol, 235, full);
                frustum(entry, vc, 1.9f, 3.4f, 3.2f, 4.4f, 2.35f, 3.65f, 2.75f, 4.15f, 6.5f, plumeLen, plumeCol, 235, full);
            }
            if (suit.hasWeapon(SuitWeapon.MICRO_MISSILES) || suit.hasWeapon(SuitWeapon.TANK_BUSTER)) {
                int tipCol = suit.hasWeapon(SuitWeapon.TANK_BUSTER) ? 0xFF2200 : 0xFF6B00;
                for (int r = 0; r < 2; r++) for (int c = 0; c < 3; c++) {
                    float mx = -6.4f + c * 1.35f, my = -3.4f + r * 1.45f;
                    box(entry, vc, mx, my, -2.0f, mx + 0.7f, my + 0.7f, -1.55f, tipCol, 255, full);
                }
            }
            if (suit.getActiveWeapon() == SuitWeapon.PROTON_CANNON) {
                octPrismZ(entry, vc, 5.6f, -2.8f, -11.9f, -11.3f, 1.45f, 0x38BDF8, full);
                octPrismZ(entry, vc, 5.6f, -2.8f, -12.05f, -11.7f, 0.85f, 0xFFFFFF, full);
                box(entry, vc, 3.4f, -3.3f, -10.5f, 3.9f, -2.3f, -2.8f, 0x38BDF8, 240, full);
                box(entry, vc, 7.3f, -3.3f, -10.5f, 7.8f, -2.3f, -2.8f, 0x38BDF8, 240, full);
            } else if (suit.hasWeapon(SuitWeapon.SHOULDER_MINIGUN)) {
                octPrismZ(entry, vc, 4.9f, -2.4f, -7.5f, -7.2f, 0.7f, 0xFBBF24, full);
            } else if (suit.hasWeapon(SuitWeapon.SONIC_DISRUPTOR) || suit.hasWeapon(SuitWeapon.ORBITAL_STRIKE)) {
                octPrismZ(entry, vc, 4.5f, -2.0f, -6.45f, -6.0f, 0.55f, glow, full);
            }
        });
    }

    public static void renderArm(MatrixStack matrices, OrderedRenderCommandQueue queue, SuitData suit, boolean right,
                                 int pri, int sec, int glow, int light) {
        int dark = 0x151B26;
        int gunmetal = 0x2D3748;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        boolean hulk = suit.getScale() == SuitScale.HULKBUSTER || suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS);
        boolean nano = suit.getAlloy() == SuitAlloy.NANOTECH || suit.getAlloy() == SuitAlloy.URU_ENCHANTED;
        float pSize = hulk ? 1.25f : 0.0f;
        float s = right ? -1.0f : 1.0f; // Mirror X cleanly between Right (-X outward) and Left (+X outward)

        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            // Inner dark mechanical actuator arm
            box(entry, vc, right ? -3.1f : -1.1f, -1.5f, -2.1f, right ? 1.1f : 3.1f, 10.1f, 2.1f, dark, 255, light);

            // 3-Tier Overlapping Curved Shoulder Pauldron (sculpted frustum dome!)
            float xOut = right ? (-4.25f - pSize) : (4.25f + pSize);
            float xIn = right ? 1.35f : -1.35f;
            float minX = Math.min(xOut, xIn), maxX = Math.max(xOut, xIn);
            frustum(entry, vc,
                minX + (right ? 0.5f : 0.0f), -2.5f - pSize * 0.5f, maxX - (right ? 0.0f : 0.5f), 2.5f + pSize * 0.5f,
                minX, -3.0f - pSize * 0.5f, maxX, 3.0f + pSize * 0.5f,
                -3.25f - pSize, 1.9f, pri, 255, light);
            // Outer sculpted pauldron trim cap
            float capX1 = right ? (-4.55f - pSize) : (3.75f + pSize);
            float capX2 = right ? (-3.75f - pSize) : (4.55f + pSize);
            frustum(entry, vc, capX1, -2.0f, capX2, 2.0f, capX1, -2.35f, capX2, 2.35f, -2.3f - pSize * 0.5f, 1.5f, sec, 255, light);

            // Sculpted Tapered Bicep Armor
            float bx1 = right ? -3.6f : -1.35f, bx2 = right ? 1.35f : 3.6f;
            frustum(entry, vc, bx1, -2.55f, bx2, 2.55f, bx1 + (right ? 0.2f : 0f), -2.35f, bx2 - (right ? 0f : 0.2f), 2.35f, 2.0f, 5.5f, sec, 255, light);

            // Sculpted Heavy Forearm Gauntlet (tapers slightly toward wrist, with armored knuckle guard)
            float fx1 = right ? (-3.85f - pSize * 0.45f) : (-1.55f), fx2 = right ? 1.55f : (3.85f + pSize * 0.45f);
            frustum(entry, vc, fx1, -2.75f - pSize * 0.4f, fx2, 2.75f + pSize * 0.4f,
                fx1 + (right ? 0.2f : 0f), -2.55f, fx2 - (right ? 0f : 0.2f), 2.55f,
                5.8f, 10.6f, pri, 255, light);
            box(entry, vc, fx1 - (right ? 0.1f : 0f), 9.2f, -2.8f, fx2 + (right ? 0f : 0.1f), 10.4f, 2.8f, sec, 255, light);

            // Right-Arm Specific Modular 3D Weapons
            if (right) {
                if (suit.hasWeapon(SuitWeapon.WRIST_LASER)) {
                    box(entry, vc, -4.55f, 6.2f, -1.5f, -3.65f, 10.2f, 1.5f, gunmetal, 255, light);
                    box(entry, vc, -4.75f, 6.8f, -1.1f, -4.35f, 7.4f, 1.1f, sec, 255, light);
                    box(entry, vc, -4.75f, 8.0f, -1.1f, -4.35f, 8.6f, 1.1f, sec, 255, light);
                }
                if (suit.getActiveWeapon() == SuitWeapon.PLASMA_CANNON) {
                    box(entry, vc, -4.35f, 6.0f, -3.35f, 2.15f, 11.2f, 3.35f, gunmetal, 255, light);
                    box(entry, vc, -4.15f, 10.8f, -3.25f, 1.95f, 15.2f, -1.6f, pri, 255, light);
                    box(entry, vc, -4.15f, 10.8f, 1.6f, 1.95f, 15.2f, 3.25f, pri, 255, light);
                    box(entry, vc, -4.45f, 7.6f, -3.55f, 2.25f, 9.0f, 3.55f, sec, 255, light);
                    box(entry, vc, -4.35f, 12.6f, -3.45f, 2.15f, 13.6f, 3.45f, sec, 255, light);
                }
            }
        });

        queue.submitCustom(matrices, emissiveLayer(), (entry, vc) -> {
            float palmX = right ? -1.0f : 1.0f;
            // 8-Sided Glowing Repulsor Palm
            octPrismY(entry, vc, palmX, 0.0f, 10.45f, 10.85f, 1.1f, glow, full);
            if (suit.flightEnabled()) {
                var mc = net.minecraft.client.MinecraftClient.getInstance();
                boolean flying = mc.player != null && !mc.player.isOnGround() && mc.player.getAbilities().flying;
                int fMode = Math.floorMod(suit.flightMode(), 3);
                if (mc.player != null && mc.player.isSprinting() && fMode == SuitData.FLIGHT_NORMAL) fMode = SuitData.FLIGHT_FAST;
                boolean suppressRightFist = flying && right && fMode == SuitData.FLIGHT_SUPERSONIC;
                if (flying && !suppressRightFist) {
                    float len = fMode == SuitData.FLIGHT_SUPERSONIC ? 11.5f : (fMode == SuitData.FLIGHT_FAST ? 9.5f : 7.5f);
                    drawTeardropThrusterPlume(entry, vc, palmX, 0.0f, 10.75f, len, 1.25f, full);
                }
            }
            if (nano) {
                float lx = right ? -3.9f : 3.7f;
                box(entry, vc, lx, 6.8f, -0.45f, lx + 0.2f, 9.0f, 0.45f, glow, 225, full);
            }
            // Makluan Ten Rings glowing golden forearm rings (5 on each arm!)
            if (suit.getActiveWeapon() == SuitWeapon.TEN_RINGS_BEAM) {
                float cx = right ? -1.15f : 1.15f;
                for (int ri = 0; ri < 5; ri++) {
                    float ry = 5.6f + ri * 1.05f;
                    octPrismY(entry, vc, cx, 0.0f, ry, ry + 0.35f, 2.95f, 0xFACC15, full);
                }
            }
            // Whiplash Dual Arc Whip glowing electric wrist emitters!
            if (suit.getActiveWeapon() == SuitWeapon.ARC_WHIP_LASH) {
                float cx = right ? -1.15f : 1.15f;
                octPrismY(entry, vc, cx, 0.0f, 9.8f, 11.2f, 2.8f, 0x38BDF8, full);
            }
            if (right) {
                float armDeploy = com.pachecows.ironcraft.IronCraftClient.getWeaponDeployProgress();
                if (suit.getActiveWeapon() == SuitWeapon.ENERGY_BLADE && armDeploy > 0.05f) {
                    // Glowing 3D Nanotech Energy Blade smoothly extends out of right forearm!
                    float tipY = 10.6f + 9.9f * armDeploy;
                    frustum(entry, vc, -1.6f, -0.35f, -0.6f, 0.35f, -1.2f, -0.1f, -1.0f, 0.1f, 10.6f, tipY, glow, 235, full);
                    frustum(entry, vc, -1.35f, -0.18f, -0.85f, 0.18f, -1.15f, -0.05f, -1.05f, 0.05f, 10.6f, tipY - 0.8f, 0xFFFFFF, 255, full);
                }
                if (suit.getActiveWeapon() == SuitWeapon.FLAMETHROWER && armDeploy > 0.05f) {
                    float ext = 2.6f * armDeploy;
                    box(entry, vc, -4.3f, 9.6f, -0.8f, -3.4f, 9.6f + ext, 0.8f, 0xFF6B00, 235, full);
                    box(entry, vc, -4.1f, 9.8f + ext * 0.6f, -0.45f, -3.6f, 10.4f + ext, 0.45f, 0xFEF08A, 255, full);
                }
                if (suit.getActiveWeapon() == SuitWeapon.CRYO_BEAM && armDeploy > 0.05f) {
                    box(entry, vc, -4.4f, 8.2f, -1.0f, -3.5f, 9.0f + 3.0f * armDeploy, 1.0f, 0x7DD3FC, 235, full);
                }
                if (suit.getActiveWeapon() == SuitWeapon.GRAVITY_BEAM && armDeploy > 0.05f) {
                    octPrismY(entry, vc, -1.15f, 0.0f, 10.2f, 10.8f + 1.5f * armDeploy, 2.9f, 0xA855F7, full);
                }
                if (suit.hasWeapon(SuitWeapon.WRIST_LASER)) {
                    int lc = suit.getActiveWeapon() == SuitWeapon.WRIST_LASER ? 0xFF1E1E : 0xAA1111;
                    box(entry, vc, -4.65f, 9.4f, -0.9f, -3.85f, 10.6f, 0.9f, lc, 255, full);
                }
                if (suit.getActiveWeapon() == SuitWeapon.ENERGY_BLADE) {
                    frustum(entry, vc, -4.15f, -6.5f, -3.45f, -1.8f, -3.95f, -11.5f, -3.65f, -1.8f, 7.6f, 9.2f, glow, 230, full);
                    box(entry, vc, -3.88f, 8.15f, -11.8f, -3.68f, 8.75f, -2.0f, 0xFFFFFF, 255, full);
                }
                if (suit.getActiveWeapon() == SuitWeapon.PLASMA_CANNON) {
                    octPrismY(entry, vc, -1.1f, 0.0f, 13.5f, 14.5f, 1.6f, glow, full);
                    octPrismY(entry, vc, -1.1f, 0.0f, 14.1f, 14.8f, 0.9f, 0xFFFFFF, full);
                }
            } else if (suit.shieldEnabled()) {
                // Layered 3D Hard-Light Holographic Energy Shield!
                box(entry, vc, 4.15f, 1.5f, -6.8f, 4.75f, 13.5f, 6.2f, glow, 105, full);
                box(entry, vc, 4.05f, 1.2f, -7.1f, 4.85f, 1.9f, 6.5f, 0xE0F2FE, 225, full);
                box(entry, vc, 4.05f, 13.1f, -7.1f, 4.85f, 13.8f, 6.5f, 0xE0F2FE, 225, full);
                box(entry, vc, 4.05f, 1.2f, -7.1f, 4.85f, 13.8f, -6.4f, 0xE0F2FE, 225, full);
                box(entry, vc, 4.05f, 1.2f, 5.8f, 4.85f, 13.8f, 6.5f, 0xE0F2FE, 225, full);
                octPrismX(entry, vc, 4.0f, 4.9f, 7.5f, -0.3f, 2.0f, 0xFFFFFF, full);
            }
        });
    }

    public static void renderPelvis(MatrixStack matrices, OrderedRenderCommandQueue queue, int pri, int sec, int light) {
        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            frustum(entry, vc, -4.65f, -2.9f, 4.65f, 2.9f, -4.15f, -2.75f, 4.15f, 2.75f, 10.2f, 12.6f, sec, 255, light);
            frustum(entry, vc, -1.85f, -3.2f, 1.85f, -2.4f, -1.25f, -3.1f, 1.25f, -2.4f, 10.4f, 12.6f, pri, 255, light);
        });
    }

    public static void renderThigh(MatrixStack matrices, OrderedRenderCommandQueue queue, SuitData suit, boolean right,
                                   int pri, int sec, int glow, int light) {
        int dark = 0x151B26;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        boolean nano = suit.getAlloy() == SuitAlloy.NANOTECH || suit.getAlloy() == SuitAlloy.URU_ENCHANTED;
        boolean hulk = suit.getScale() == SuitScale.HULKBUSTER || suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS);
        float h = hulk ? 0.45f : 0.0f;

        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            box(entry, vc, -2.2f, 0.0f, -2.2f, 2.2f, 6.4f, 2.2f, dark, 255, light);
            // Tapered muscular thigh armor plate
            frustum(entry, vc, -2.7f - h, -2.7f - h, 2.7f + h, 2.7f + h,
                -2.45f - h * 0.5f, -2.45f - h * 0.5f, 2.45f + h * 0.5f, 2.45f + h * 0.5f,
                0.15f, 5.9f, pri, 255, light);
            // Outer sculpted thigh plate
            float sx = right ? (-3.0f - h) : (2.35f + h);
            frustum(entry, vc, sx, -1.8f, sx + 0.65f, 1.8f, sx, -1.4f, sx + 0.65f, 1.4f, 0.8f, 5.2f, sec, 255, light);
            // Angular protruding 3D Knee Cap Actuator
            frustum(entry, vc, -1.95f, -3.2f - h, 1.95f, -2.1f, -1.45f, -3.35f - h, 1.45f, -2.1f, 4.3f, 6.9f, sec, 255, light);
            box(entry, vc, -1.1f, 4.85f, -3.45f - h, 1.1f, 6.25f, -2.9f, pri, 255, light);
        });
        if (nano) {
            queue.submitCustom(matrices, emissiveLayer(), (entry, vc) -> {
                float sx = right ? -3.05f : 2.9f;
                box(entry, vc, sx, 2.1f, -0.4f, sx + 0.15f, 4.3f, 0.4f, glow, 225, full);
            });
        }
    }

    public static void renderBoot(MatrixStack matrices, OrderedRenderCommandQueue queue, SuitData suit, boolean right,
                                  int pri, int sec, int glow, int light) {
        int dark = 0x151B26;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        boolean hulk = suit.getScale() == SuitScale.HULKBUSTER || suit.hasAbility(SuitAbility.HULKBUSTER_SERVOS);
        float h = hulk ? 0.5f : 0.0f;

        queue.submitCustom(matrices, solidLayer(), (entry, vc) -> {
            // Tapered Sculpted Shin Greave
            frustum(entry, vc, -2.55f - h * 0.5f, -2.55f - h * 0.5f, 2.55f + h * 0.5f, 2.55f + h * 0.5f,
                -2.8f - h, -2.85f - h, 2.8f + h, 2.8f + h, 6.3f, 12.1f, pri, 255, light);
            // Sculpted Front Shin Guard Ridge
            frustum(entry, vc, -1.65f, -3.05f - h, 1.65f, -2.3f, -1.35f, -3.2f - h, 1.35f, -2.3f, 6.8f, 10.6f, sec, 255, light);
            // Beveled Armored Sabaton Foot & Toe Cap
            frustum(entry, vc, -2.55f - h, -3.55f - h, 2.55f + h, -2.1f,
                -2.75f - h, -4.1f - h, 2.75f + h, -2.1f, 10.0f, 12.2f, sec, 255, light);
            box(entry, vc, -2.1f, 10.6f, -4.2f - h, 2.1f, 12.1f, -3.4f, pri, 255, light);
            // Rear Ankle Stabilizer Fin
            frustum(entry, vc, -1.25f, 2.4f, 1.25f, 3.1f, -1.45f, 2.4f, 1.45f, 3.65f, 7.6f, 11.6f, dark, 255, light);
        });

        queue.submitCustom(matrices, emissiveLayer(), (entry, vc) -> {
            // 8-Sided Glowing Boot Jet Nozzle
            octPrismY(entry, vc, 0.0f, 0.0f, 12.0f, 12.45f, 1.65f, glow, full);
            if (suit.flightEnabled()) {
                var mc = net.minecraft.client.MinecraftClient.getInstance();
                boolean flying = mc.player != null && !mc.player.isOnGround() && mc.player.getAbilities().flying;
                if (flying) {
                    int fMode = Math.floorMod(suit.flightMode(), 3);
                    if (mc.player.isSprinting() && fMode == SuitData.FLIGHT_NORMAL) fMode = SuitData.FLIGHT_FAST;
                    float len = fMode == SuitData.FLIGHT_SUPERSONIC ? 21.0f : (fMode == SuitData.FLIGHT_FAST ? 16.5f : 12.5f);
                    drawTeardropThrusterPlume(entry, vc, 0.0f, -0.4f, 12.35f, len, 1.78f, full);
                }
            }
        });
    }

    /**
     * Sculpted 8-sided 4-stage teardrop-to-needle golden-cream repulsor thruster plume
     * (bulbous white-cream emitter swelling -> pale gold mid-body -> sharp golden-amber needle tip!).
     */
    private static void drawTeardropThrusterPlume(MatrixStack.Entry entry, VertexConsumer vc,
                                                  float cx, float cz, float yStart, float baseLen, float bulbR, int light) {
        float flicker = 0.92f + 0.10f * (float) Math.sin(System.currentTimeMillis() * 0.045);
        float L = baseLen * flicker;
        // 4 Smooth octagonal tapered rings forming the iconic teardrop-needle silhouette
        octFrustumY(entry, vc, cx, cz, yStart,            yStart + L * 0.14f, bulbR * 0.62f, bulbR * 1.05f, 0xFFFBEB, 235, light);
        octFrustumY(entry, vc, cx, cz, yStart + L * 0.14f, yStart + L * 0.38f, bulbR * 1.05f, bulbR * 0.74f, 0xFEF08A, 220, light);
        octFrustumY(entry, vc, cx, cz, yStart + L * 0.38f, yStart + L * 0.72f, bulbR * 0.74f, bulbR * 0.30f, 0xFACC15, 200, light);
        octFrustumY(entry, vc, cx, cz, yStart + L * 0.72f, yStart + L * 1.00f, bulbR * 0.30f, 0.04f,         0xEAB308, 180, light);
        // White-hot inner core
        octFrustumY(entry, vc, cx, cz, yStart,            yStart + L * 0.50f, bulbR * 0.45f, 0.04f,         0xFFFFFF, 248, light);
    }

    private static void octFrustumY(MatrixStack.Entry entry, VertexConsumer vc,
                                    float cx, float cz, float yTop, float yBot, float rTop, float rBot,
                                    int rgb, int alpha, int light) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        float yT = yTop * S, yB = yBot * S, cX = cx * S, cZ = cz * S, rt = rTop * S, rb = rBot * S;
        int sides = 8;
        for (int i = 0; i < sides; i++) {
            double a0 = i * (Math.PI * 2.0 / sides);
            double a1 = (i + 1) * (Math.PI * 2.0 / sides);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            // Alternate subtle rib shading for that sculpted fluted flame look!
            float shade = (i % 2 == 0) ? 1.0f : 0.88f;
            int rr = (int) (r * shade), gg = (int) (g * shade), bb = (int) (b * shade);
            quad(entry, vc,
                cX + c0 * rb, yB, cZ + s0 * rb,
                cX + c1 * rb, yB, cZ + s1 * rb,
                cX + c1 * rt, yT, cZ + s1 * rt,
                cX + c0 * rt, yT, cZ + s0 * rt,
                rr, gg, bb, alpha, light, c0, 0, s0);
        }
    }

    // --- 3D MESH PRIMITIVES ---

    public static void box(MatrixStack.Entry entry, VertexConsumer vc,
                           float x1, float y1, float z1, float x2, float y2, float z2,
                           int rgb, int alpha, int light) {
        frustum(entry, vc, x1, z1, x2, z2, x1, z1, x2, z2, y1, y2, rgb, alpha, light);
    }

    /**
     * Draws a true tapered 3D frustum between yTop (tx1..tx2, tz1..tz2) and yBot (bx1..bx2, bz1..bz2).
     */
    public static void frustum(MatrixStack.Entry entry, VertexConsumer vc,
                               float tx1, float tz1, float tx2, float tz2,
                               float bx1, float bz1, float bx2, float bz2,
                               float yTop, float yBot, int rgb, int alpha, int light) {
        float tX1 = tx1 * S, tZ1 = tz1 * S, tX2 = tx2 * S, tZ2 = tz2 * S;
        float bX1 = bx1 * S, bZ1 = bz1 * S, bX2 = bx2 * S, bZ2 = bz2 * S;
        float yT = yTop * S, yB = yBot * S;

        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        int rS = (int) (r * 0.85f), gS = (int) (g * 0.85f), bS = (int) (b * 0.85f);
        int rB = (int) (r * 0.68f), gB = (int) (g * 0.68f), bB = (int) (b * 0.68f);

        // Front (-Z)
        quad(entry, vc, bX1, yB, bZ1, bX2, yB, bZ1, tX2, yT, tZ1, tX1, yT, tZ1, r, g, b, alpha, light, 0, 0, -1);
        // Back (+Z)
        quad(entry, vc, bX2, yB, bZ2, bX1, yB, bZ2, tX1, yT, tZ2, tX2, yT, tZ2, r, g, b, alpha, light, 0, 0, 1);
        // Left (-X)
        quad(entry, vc, bX1, yB, bZ2, bX1, yB, bZ1, tX1, yT, tZ1, tX1, yT, tZ2, rS, gS, bS, alpha, light, -1, 0, 0);
        // Right (+X)
        quad(entry, vc, bX2, yB, bZ1, bX2, yB, bZ2, tX2, yT, tZ2, tX2, yT, tZ1, rS, gS, bS, alpha, light, 1, 0, 0);
        // Top (yT)
        quad(entry, vc, tX1, yT, tZ2, tX1, yT, tZ1, tX2, yT, tZ1, tX2, yT, tZ2, r, g, b, alpha, light, 0, -1, 0);
        // Bottom (yB)
        quad(entry, vc, bX1, yB, bZ1, bX1, yB, bZ2, bX2, yB, bZ2, bX2, yB, bZ1, rB, gB, bB, alpha, light, 0, 1, 0);
    }

    public static void octPrismZ(MatrixStack.Entry entry, VertexConsumer vc, float cx, float cy, float z1, float z2, float rad, int rgb, int light) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        float zA = z1 * S, zB = z2 * S;
        for (int i = 0; i < 8; i++) {
            double a1 = i * Math.PI / 4.0, a2 = (i + 1) * Math.PI / 4.0;
            float x1 = (cx + (float) Math.cos(a1) * rad) * S, y1 = (cy + (float) Math.sin(a1) * rad) * S;
            float x2 = (cx + (float) Math.cos(a2) * rad) * S, y2 = (cy + (float) Math.sin(a2) * rad) * S;
            float cX = cx * S, cY = cy * S;
            quad(entry, vc, x1, y1, zA, x2, y2, zA, x2, y2, zB, x1, y1, zB, (int)(r*0.85f), (int)(g*0.85f), (int)(b*0.85f), 255, light, 0, 0, -1);
            quad(entry, vc, cX, cY, zA, x1, y1, zA, x2, y2, zA, cX, cY, zA, r, g, b, 255, light, 0, 0, -1);
            quad(entry, vc, cX, cY, zB, x2, y2, zB, x1, y1, zB, cX, cY, zB, r, g, b, 255, light, 0, 0, 1);
        }
    }

    public static void octPrismX(MatrixStack.Entry entry, VertexConsumer vc, float x1, float x2, float cy, float cz, float rad, int rgb, int light) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        float xA = x1 * S, xB = x2 * S;
        for (int i = 0; i < 8; i++) {
            double a1 = i * Math.PI / 4.0, a2 = (i + 1) * Math.PI / 4.0;
            float y1 = (cy + (float) Math.cos(a1) * rad) * S, z1 = (cz + (float) Math.sin(a1) * rad) * S;
            float y2 = (cy + (float) Math.cos(a2) * rad) * S, z2 = (cz + (float) Math.sin(a2) * rad) * S;
            float cY = cy * S, cZ = cz * S;
            quad(entry, vc, xA, y1, z1, xA, y2, z2, xB, y2, z2, xB, y1, z1, (int)(r*0.85f), (int)(g*0.85f), (int)(b*0.85f), 255, light, 1, 0, 0);
            quad(entry, vc, xA, cY, cZ, xA, y1, z1, xA, y2, z2, xA, cY, cZ, r, g, b, 255, light, -1, 0, 0);
            quad(entry, vc, xB, cY, cZ, xB, y2, z2, xB, y1, z1, xB, cY, cZ, r, g, b, 255, light, 1, 0, 0);
        }
    }

    public static void octPrismY(MatrixStack.Entry entry, VertexConsumer vc, float cx, float cz, float y1, float y2, float rad, int rgb, int light) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        float yA = y1 * S, yB = y2 * S;
        for (int i = 0; i < 8; i++) {
            double a1 = i * Math.PI / 4.0, a2 = (i + 1) * Math.PI / 4.0;
            float x1 = (cx + (float) Math.cos(a1) * rad) * S, z1 = (cz + (float) Math.sin(a1) * rad) * S;
            float x2 = (cx + (float) Math.cos(a2) * rad) * S, z2 = (cz + (float) Math.sin(a2) * rad) * S;
            float cX = cx * S, cZ = cz * S;
            quad(entry, vc, x1, yA, z1, x2, yA, z2, x2, yB, z2, x1, yB, z1, (int)(r*0.85f), (int)(g*0.85f), (int)(b*0.85f), 255, light, 0, 1, 0);
            quad(entry, vc, cX, yB, cZ, x1, yB, z1, x2, yB, z2, cX, yB, cZ, r, g, b, 255, light, 0, 1, 0);
        }
    }

    private static void quad(MatrixStack.Entry entry, VertexConsumer vc,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             int r, int g, int b, int a, int light,
                             float nx, float ny, float nz) {
        vc.vertex(entry, x1, y1, z1).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        vc.vertex(entry, x2, y2, z2).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        vc.vertex(entry, x3, y3, z3).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        vc.vertex(entry, x4, y4, z4).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
    }
}
