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
 * Renders full custom 3D Multiblock Machine Models when formed:
 * - Veronica Orbital Launch Tower + 3D Rocket Satellite
 * - Stark Particle Accelerator 3x3 Rotating Prism Ring & Levitating New Element Core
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
        if (bs.getBlock() instanceof VeronicaLaunchPadBlock) {
            state.isVeronicaPad = true;
            state.isHoloTable = false;
            state.formed = bs.get(VeronicaLaunchPadBlock.FORMED);
        } else if (bs.getBlock() instanceof ParticleAcceleratorBlock) {
            state.isVeronicaPad = false;
            state.isHoloTable = false;
            state.formed = bs.get(ParticleAcceleratorBlock.FORMED);
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.StarkHoloTableBlock) {
            state.isVeronicaPad = false;
            state.isHoloTable = true;
            state.isGiantReactor = false;
            state.isTurret = false;
            state.formed = true;
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.GiantArcReactorBlock) {
            state.isVeronicaPad = false;
            state.isHoloTable = false;
            state.isGiantReactor = true;
            state.isTurret = false;
            state.formed = true;
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.StarkTurretBlock) {
            state.isVeronicaPad = false;
            state.isHoloTable = false;
            state.isGiantReactor = false;
            state.isTurret = true;
            state.isForcefield = false;
            state.formed = true;
        } else if (bs.getBlock() instanceof com.pachecows.ironcraft.block.StarkForcefieldBlock) {
            state.isVeronicaPad = false;
            state.isHoloTable = false;
            state.isGiantReactor = false;
            state.isTurret = false;
            state.isForcefield = true;
            state.formed = true;
        }
    }

    @Override
    public void render(MachineState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (!state.formed) return;

        int light = state.lightmapCoordinates;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        float spin = (System.currentTimeMillis() % 8000L) / 8000.0f * 360.0f;

        matrices.push();
        matrices.translate(0.5, 1.0, 0.5);

        if (state.isForcefield) {
            // --- STARK BASE FORCEFIELD DOME EMITTER ---
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0f, 12.0f, 4.0f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 12.0f, 14.0f, 18.0f, 0x22D3EE, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 24.0f, 25.5f, 12.0f, 0xE0F2FE, full);
            });
        } else if (state.isGiantReactor) {
            // --- GIANT STARK INDUSTRIES MAIN PLANT ARC REACTOR (IRON MAN 1) ---
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin * 0.7f));
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0f, 3.0f, 12.0f, 0x334155, light);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 3.0f, 18.0f, 9.5f, 0x64748B, light);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 18.0f, 21.0f, 12.0f, 0xD97706, light);
            });
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 4.0f, 17.0f, 10.2f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 7.0f, 14.0f, 11.2f, 0xE0F2FE, full);
            });
        } else if (state.isTurret) {
            // --- AUTOMATED STARK LASER DEFENSE TURRET ---
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin * 1.4f));
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0f, 6.0f, 5.5f, 0x334155, light);
                IronSuitMesh.box(entry, vc, -4.5f, 6.0f, -5.0f, 4.5f, 12.0f, 5.0f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, -2.0f, 7.5f, -13.0f, 2.0f, 10.5f, -5.0f, 0x475569, 255, light);
            });
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                IronSuitMesh.box(entry, vc, -1.2f, 8.2f, -14.0f, 1.2f, 9.8f, -12.5f, 0x38BDF8, 255, full);
            });
        } else if (state.isHoloTable) {
            // --- FLOATING 3D STARK HOLOGRAM COMMAND MAP ---
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                // Cyan upward holographic projection cone + floating map disc
                IronSuitMesh.frustum(entry, vc, -10.5f, -10.5f, 10.5f, 10.5f, -2.5f, -2.5f, 2.5f, 2.5f, 10.0f, 0.5f, 0x38BDF8, 80, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 9.5f, 10.3f, 11.5f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 10.3f, 10.9f, 7.0f, 0x22D3EE, full);
                // Miniature holographic terrain & Stark Tower spire at center
                IronSuitMesh.box(entry, vc, -1.2f, 10.5f, -1.2f, 1.2f, 19.0f, 1.2f, 0xE0F2FE, 210, full);
                // Floating tactical blips (Cyan = Stands, Gold = Sentries, Red = Bosses)
                IronSuitMesh.box(entry, vc, -6.5f, 12.0f, -4.0f, -5.0f, 13.5f, -2.5f, 0x38BDF8, 235, full);
                IronSuitMesh.box(entry, vc, 5.0f, 13.0f, -5.0f, 6.5f, 14.5f, -3.5f, 0xFACC15, 235, full);
                IronSuitMesh.box(entry, vc, -3.0f, 14.5f, 5.5f, -1.5f, 16.0f, 7.0f, 0xEF4444, 235, full);
                IronSuitMesh.box(entry, vc, 4.5f, 11.8f, 4.5f, 6.0f, 13.3f, 6.0f, 0x4ADE80, 235, full);
            });
        } else if (state.isVeronicaPad) {
            // --- FULL 3D VERONICA ORBITAL LAUNCH TOWER + 3D ROCKET SATELLITE ---
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                // Heavy launch gantry tower spine behind pad
                IronSuitMesh.box(entry, vc, -6f, 0f, 14f, 6f, 64f, 22f, 0x334155, 255, light);
                // Twin red-and-gold Stark umbilical clamp arms embracing the rocket
                IronSuitMesh.box(entry, vc, -14f, 22f, -2f, -6f, 26f, 16f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, 6f, 22f, -2f, 14f, 26f, 16f, 0xB21818, 255, light);
                IronSuitMesh.box(entry, vc, -14f, 44f, -2f, -6f, 48f, 16f, 0xE6B83A, 255, light);
                IronSuitMesh.box(entry, vc, 6f, 44f, -2f, 14f, 48f, 16f, 0xE6B83A, 255, light);

                // 3D Veronica Satellite Rocket sitting on the pad (if not yet launched, or ready for next payload!)
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 2f, 42f, 7.5f, 0xE2E8F0, light);
                // Red & Gold Stark Orbital Fairing Nose Cone
                IronSuitMesh.frustum(entry, vc, -2.0f, -2.0f, 2.0f, 2.0f, -7.5f, -7.5f, 7.5f, 7.5f, 56f, 42f, 0xB21818, 255, light);
                // 4 Angled Rocket Tail Fins
                IronSuitMesh.box(entry, vc, -12f, 0f, -1.5f, 12f, 12f, 1.5f, 0x475569, 255, light);
                IronSuitMesh.box(entry, vc, -1.5f, 0f, -12f, 1.5f, 12f, 12f, 0x475569, 255, light);
            });
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                // Glowing cyan launch pad halo & rocket thruster core
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 0.2f, 2.0f, 9.0f, 0x38BDF8, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 28f, 34f, 7.8f, 0xF59E0B, full);
            });
        } else {
            // --- FULL 3D STARK PARTICLE ACCELERATOR PRISM RING MACHINE ---
            queue.submitCustom(matrices, IronSuitMesh.solidLayer(), (entry, vc) -> {
                // 4 Corner Vertical Prism Emitter Pylons on the 3x3 ring
                float[][] corners = {{-18f, -18f}, {18f, -18f}, {-18f, 18f}, {18f, 18f}};
                for (float[] c : corners) {
                    IronSuitMesh.frustum(entry, vc, c[0] - 2.5f, c[1] - 2.5f, c[0] + 2.5f, c[1] + 2.5f,
                        c[0] - 4f, c[1] - 4f, c[0] + 4f, c[1] + 4f, 30f, 0f, 0x334155, 255, light);
                }
            });

            // Rotating glowing 3D Prism Energy Ring & Levitating Core!
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
            queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
                // Levitating incandescent New Element plasma core
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 12f, 22f, 5.2f, 0x00F5D4, full);
                IronSuitMesh.octPrismY(entry, vc, 0f, 0f, 14f, 20f, 3.0f, 0xFFFFFF, full);
                // 4 horizontal laser prism beams converging onto the core!
                IronSuitMesh.box(entry, vc, -18f, 16f, -1.2f, 18f, 18f, 1.2f, 0x38BDF8, 220, full);
                IronSuitMesh.box(entry, vc, -1.2f, 16f, -18f, 1.2f, 18f, 18f, 0x38BDF8, 220, full);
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
