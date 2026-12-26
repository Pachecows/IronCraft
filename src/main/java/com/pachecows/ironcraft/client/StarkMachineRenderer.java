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
            state.formed = bs.get(VeronicaLaunchPadBlock.FORMED);
        } else if (bs.getBlock() instanceof ParticleAcceleratorBlock) {
            state.isVeronicaPad = false;
            state.formed = bs.get(ParticleAcceleratorBlock.FORMED);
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

        if (state.isVeronicaPad) {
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
