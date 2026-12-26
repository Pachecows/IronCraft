package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.block.ParticleAcceleratorBlock;
import com.pachecows.ironcraft.block.StarkMachineBlockEntity;
import com.pachecows.ironcraft.block.VeronicaLaunchPadBlock;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * Renders living, animated 3D Stark Machines & Multiblocks:
 * - Veronica Orbital Launch Tower + 3D Rocket Satellite
 * - Stark Particle Accelerator 3x3 Rotating Prism Ring, Orbiting Plasma Bolts & New Element Core
 * - Giant Stark Arc Reactor with Counter-Rotating Copper Coils & Plasma Arcs
 * - Automated Twin-Barrel Stark Defense Turret with Radar Dish
 * - Multi-Axis Gyroscopic Forcefield Emitter
 * - Multi-Layer Holographic Command Table with Sweeping Radar Pulse
 */
public class StarkMachineRenderer implements BlockEntityRenderer<StarkMachineBlockEntity, StarkMachineRenderer.MachineState> {
    public static class MachineState extends BlockEntityRenderState {
        public boolean formed;
        public boolean isVeronicaPad;
        public boolean isHoloTable;
        public boolean isGiantReactor;
        public boolean isTurret;
        public boolean isForcefield;
    }

    public StarkMachineRenderer(BlockEntityRendererFactory.Context ctx) {}

    @Override
    public MachineState createRenderState() {
        return new MachineState();
    }

    @Override
    public void updateRenderState(StarkMachineBlockEntity entity, MachineState state, float tickProgress,
                                  Vec3d cameraPos, ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay) {
        BlockEntityRenderer.super.updateRenderState(entity, state, tickProgress, cameraPos, crumblingOverlay);
        var bs = entity.getCachedState();
        state.isVeronicaPad = false;
        state.isHoloTable = false;
        state.isGiantReactor = false;
        state.isTurret = false;
        state.isForcefield = false;
        if (bs.getBlock() instanceof VeronicaLaunchPadBlock) {
            state.isVeronicaPad = true;
            state.formed = bs.get(VeronicaLaunchPadBlock.FORMED);
        } else if (bs.getBlock() instanceof ParticleAcceleratorBlock) {
            state.formed = bs.get(ParticleAcceleratorBlock.FORMED);
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.StarkHoloTableBlock) {
            state.isHoloTable = true;
            state.formed = true;
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.GiantArcReactorBlock) {
            state.isGiantReactor = true;
            state.formed = true;
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.StarkTurretBlock) {
            state.isTurret = true;
            state.formed = true;
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.StarkForcefieldBlock) {
            state.isForcefield = true;
            state.formed = true;
        }
    }

    @Override
    public void render(MachineState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (!state.formed) return;

        int light = state.lightmapCoordinates;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        long now = System.currentTimeMillis();
        float spin = (now % 8000L) / 8000.0f * 360.0f;
        float fastSpin = (now % 2600L) / 2600.0f * 360.0f;
        float pulse = 0.5f + 0.5f * (float) Math.sin(now * 0.005);

        matrices.push();
        matrices.translate(0.5, 1.0, 0.5);

        if (state.isForcefield) {
            // --- TRIPLE-AXIS GYROSCOPIC STARK FORCEFIELD DOME EMITTER ---
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0f, 3.0f, 7.5f, 0x334155, light);
                IronSuitMesh.frustum(entry, vc, -3.2f, -3.2f, 3.2f, 3.2f, -5.8f, -5.8f, 5.8f, 5.8f, 9.0f, 2.5f, 0x475569, 255, light);
            });
            // Vertical energy emitter spire
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 3.0f, 28.0f, 1.8f + pulse * 0.6f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 12.0f, 20.0f, 3.4f + pulse * 0.5f, 0xE0F2FE, full);
            });
            // Outer gyroscopic ring 1
            matrices.push();
            matrices.translate(0.0, 1.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32f));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, -0.7f, 0.7f, 13.5f, 0x38BDF8, full);
            });
            matrices.pop();
            // Counter-rotating inner gyroscopic ring 2
            matrices.push();
            matrices.translate(0.0, 1.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-fastSpin));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(48f));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, -0.6f, 0.6f, 9.8f, 0x22D3EE, full);
            });
            matrices.pop();
        } else if (state.isGiantReactor) {
            // --- GIANT STARK INDUSTRIES MAIN PLANT ARC REACTOR (COUNTER-ROTATING COILS + PLASMA ARCS) ---
            // Static titanium containment cage & 4 vertical heavy struts
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0f, 3.5f, 13.5f, 0x1E293B, light);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 22.0f, 25.0f, 13.5f, 0x334155, light);
                float[][] struts = {{-11.5f, 0f}, {11.5f, 0f}, {0f, -11.5f}, {0f, 11.5f}};
                for (float[] s : struts) {
                    IronSuitMesh.box(entry, vc, s[0] - 1.3f, 2.5f, s[1] - 1.3f, s[0] + 1.3f, 23.0f, s[1] + 1.3f, 0x475569, 255, light);
                }
            });
            // Outer rotating copper-gold induction turbine
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin * 0.8f));
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 4.0f, 6.2f, 11.8f, 0xD97706, light);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 18.8f, 21.0f, 11.8f, 0xD97706, light);
                for (int i = 0; i < 8; i++) {
                    double a = i * (Math.PI / 4.0);
                    float cx = (float) Math.cos(a) * 10.6f;
                    float cz = (float) Math.sin(a) * 10.6f;
                    IronSuitMesh.box(entry, vc, cx - 1.0f, 5.5f, cz - 1.0f, cx + 1.0f, 19.5f, cz + 1.0f, 0xB45309, 255, light);
                }
            });
            matrices.pop();
            // Counter-rotating inner plasma torus & incandescent palladium core
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-fastSpin));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 5.5f, 19.5f, 8.8f + pulse * 0.5f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 8.0f, 17.0f, 5.4f + pulse * 0.7f, 0xE0F2FE, full);
                // Crackling horizontal energy arcs between coils
                float arcY = 7.0f + pulse * 10.5f;
                IronSuitMesh.box(entry, vc, -10.5f, arcY, -0.5f, 10.5f, arcY + 1.0f, 0.5f, 0x7DD3FC, 230, full);
                IronSuitMesh.box(entry, vc, -0.5f, 24.0f - arcY, -10.5f, 0.5f, 25.0f - arcY, 10.5f, 0x38BDF8, 230, full);
            });
            matrices.pop();
        } else if (state.isTurret) {
            // --- AUTOMATED TWIN-BARREL STARK LASER DEFENSE TURRET ---
            // Fixed armored base pedestal
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0f, 4.0f, 6.2f, 0x1E293B, light);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 4.0f, 6.0f, 4.2f, 0x475569, light);
            });
            // Sweeping twin-cannon turret head
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin * 1.35f));
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                // Armored red & gold Stark turret housing
                IronSuitMesh.frustum(entry, vc, -4.6f, -5.2f, 4.6f, 5.2f, -5.2f, -5.8f, 5.2f, 5.8f, 12.8f, 6.0f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, -5.5f, 7.2f, -2.5f, 5.5f, 11.4f, 3.2f, 0xE6B83A, 255, light);
                // Twin parallel heavy railgun barrels
                IronSuitMesh.box(entry, vc, -3.1f, 8.0f, -15.0f, -1.3f, 10.2f, -5.0f, 0x334155, 255, light);
                IronSuitMesh.box(entry, vc, 1.3f, 8.0f, -15.0f, 3.1f, 10.2f, -5.0f, 0x334155, 255, light);
                // Cooling collar rings
                IronSuitMesh.box(entry, vc, -3.5f, 7.6f, -11.2f, 3.5f, 10.6f, -9.8f, 0x64748B, 255, light);
                // Top tactical sensor mast
                IronSuitMesh.box(entry, vc, -0.7f, 12.8f, 1.0f, 0.7f, 16.0f, 2.4f, 0x475569, 255, light);
            });
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                // Glowing cyan optical targeting eye & twin charged muzzle tips
                IronSuitMesh.box(entry, vc, -1.6f, 10.6f, -6.0f, 1.6f, 12.0f, -5.2f, 0x38BDF8, 255, full);
                IronSuitMesh.box(entry, vc, -2.8f, 8.4f, -16.0f, -1.6f, 9.8f, -14.6f, 0x7DD3FC, 255, full);
                IronSuitMesh.box(entry, vc, 1.6f, 8.4f, -16.0f, 2.8f, 9.8f, -14.6f, 0x7DD3FC, 255, full);
                IronSuitMesh.box(entry, vc, -1.0f, 15.8f, 0.8f, 1.0f, 17.0f, 2.6f, 0xEF4444, 240, full);
            });
            matrices.pop();
        } else if (state.isHoloTable) {
            // --- MULTI-LAYER FLOATING 3D STARK HOLOGRAM COMMAND MAP ---
            float bob = (float) Math.sin(now * 0.0035) * 0.8f;
            float radarR = 2.0f + ((now % 2400L) / 2400.0f) * 11.5f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                // Upward projection light cone
                IronSuitMesh.frustum(entry, vc, -11.5f, -11.5f, 11.5f, 11.5f, -2.5f, -2.5f, 2.5f, 2.5f, 10.0f, 0.5f, 0x38BDF8, 65, full);
                // Multi-ring holographic tactical disc
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 9.5f, 10.2f, 12.8f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 10.2f, 10.8f, 8.2f, 0x22D3EE, full);
                // Expanding live radar sweep ring
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 10.8f, 11.3f, radarR, 0xE0F2FE, full);
                // Miniature holographic Stark Tower & Avengers Compound silhouette
                IronSuitMesh.frustum(entry, vc, -1.0f, -1.0f, 1.0f, 1.0f, -2.2f, -2.2f, 2.2f, 2.2f, 21.0f + bob, 10.5f, 0xE0F2FE, 215, full);
                IronSuitMesh.box(entry, vc, -3.6f, 15.5f + bob, -1.2f, 1.5f, 16.6f + bob, 1.2f, 0x38BDF8, 220, full);
                // Bobbing tactical blips (Cyan = Stands, Gold = Sentries, Red = Bosses, Green = Allies)
                IronSuitMesh.box(entry, vc, -7.2f, 12.5f + bob, -4.5f, -5.6f, 14.2f + bob, -2.9f, 0x38BDF8, 240, full);
                IronSuitMesh.box(entry, vc, 5.4f, 13.5f - bob, -5.5f, 7.0f, 15.2f - bob, -3.9f, 0xFACC15, 240, full);
                IronSuitMesh.box(entry, vc, -3.5f, 15.0f + bob, 5.8f, -1.8f, 16.8f + bob, 7.5f, 0xEF4444, 240, full);
                IronSuitMesh.box(entry, vc, 5.0f, 12.2f - bob, 4.8f, 6.6f, 13.8f - bob, 6.4f, 0x4ADE80, 240, full);
            });
        } else if (state.isVeronicaPad) {
            // --- FULL 3D VERONICA ORBITAL LAUNCH TOWER + 3D ROCKET SATELLITE ---
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.box(entry, vc, -6f, 0f, 14f, 6f, 64f, 22f, 0x334155, 255, light);
                IronSuitMesh.box(entry, vc, -14f, 22f, -2f, -6f, 26f, 16f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, 6f, 22f, -2f, 14f, 26f, 16f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, -14f, 44f, -2f, -6f, 48f, 16f, 0xE6B83A, 255, light);
                IronSuitMesh.box(entry, vc, 6f, 44f, -2f, 14f, 48f, 16f, 0xE6B83A, 255, light);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 2f, 42f, 7.5f, 0xE2E8F0, light);
                IronSuitMesh.frustum(entry, vc, -2.0f, -2.0f, 2.0f, 2.0f, -7.5f, -7.5f, 7.5f, 7.5f, 56f, 42f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, -12f, 0f, -1.5f, 12f, 12f, 1.5f, 0x475569, 255, light);
                IronSuitMesh.box(entry, vc, -1.5f, 0f, -12f, 1.5f, 12f, 12f, 0x475569, 255, light);
            });
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0.2f, 2.2f, 9.2f + pulse * 0.4f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 28f, 34f, 7.8f, 0xF59E0B, full);
            });
        } else {
            // --- FULL 3D STARK PARTICLE ACCELERATOR PRISM RING + ORBITING PLASMA BOLTS ---
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                float[][] corners = {{-18f, -18f}, {18f, -18f}, {-18f, 18f}, {18f, 18f}};
                for (float[] c : corners) {
                    IronSuitMesh.frustum(entry, vc, c[0] - 2.5f, c[1] - 2.5f, c[0] + 2.5f, c[1] + 2.5f,
                        c[0] - 4f, c[1] - 4f, c[0] + 4f, c[1] + 4f, 30f, 0f, 0x334155, 255, light);
                    IronSuitMesh.box(entry, vc, c[0] - 3.2f, 15.0f, c[1] - 3.2f, c[0] + 3.2f, 19.0f, c[1] + 3.2f, 0xE6B83A, 255, light);
                }
            });

            // Orbiting high-speed plasma packets racing around the 3x3 ring!
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(fastSpin * 2.0f));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                for (int i = 0; i < 4; i++) {
                    double a = i * (Math.PI / 2.0);
                    float px = (float) Math.cos(a) * 16.5f;
                    float pz = (float) Math.sin(a) * 16.5f;
                    IronSuitMesh.box(entry, vc, px - 1.6f, 15.6f, pz - 1.6f, px + 1.6f, 18.4f, pz + 1.6f, 0x00F5D4, 245, full);
                }
            });
            matrices.pop();

            // Rotating glowing 3D Prism Energy Ring & Levitating New Element Core!
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 12f, 22f, 5.2f + pulse * 0.6f, 0x00F5D4, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 14f, 20f, 3.0f, 0xFFFFFF, full);
                IronSuitMesh.box(entry, vc, -18f, 16.2f, -1.0f, 18f, 17.8f, 1.0f, 0x38BDF8, 225, full);
                IronSuitMesh.box(entry, vc, -1.0f, 16.2f, -18f, 1.0f, 17.8f, 18f, 0x38BDF8, 225, full);
            });
            matrices.pop();
        }

        matrices.pop();
    }

    @Override
    public boolean rendersOutsideBoundingBox() {
        return true;
    }
}
