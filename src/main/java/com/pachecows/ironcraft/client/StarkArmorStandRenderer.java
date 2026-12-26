package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.block.StarkArmorStandBlock;
import com.pachecows.ironcraft.block.StarkArmorStandBlockEntity;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitScale;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class StarkArmorStandRenderer implements BlockEntityRenderer<StarkArmorStandBlockEntity, StarkArmorStandRenderer.StandRenderState> {
    public static class StandRenderState extends BlockEntityRenderState {
        public boolean hasHead, hasChest, hasLegs, hasBoots;
        public SuitData suitData = SuitData.DEFAULT;
        public int reactorTier = 3;
        public int primaryColor = 0xB21818;
        public int secondaryColor = 0xE6B83A;
        public int glowColor = 0x38BDF8;
        public float suitScale = 1.0f;
        public Direction facing = Direction.NORTH;
    }

    public StarkArmorStandRenderer(BlockEntityRendererFactory.Context ctx) {}

    @Override
    public StandRenderState createRenderState() {
        return new StandRenderState();
    }

    @Override
    public void updateRenderState(StarkArmorStandBlockEntity entity, StandRenderState state, float tickProgress,
                                  Vec3d cameraPos, ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay) {
        BlockEntityRenderer.super.updateRenderState(entity, state, tickProgress, cameraPos, crumblingOverlay);
        ItemStack head = entity.getPiece(0);
        ItemStack chest = entity.getPiece(1);
        ItemStack legs = entity.getPiece(2);
        ItemStack boots = entity.getPiece(3);

        state.hasHead = !head.isEmpty();
        state.hasChest = !chest.isEmpty();
        state.hasLegs = !legs.isEmpty();
        state.hasBoots = !boots.isEmpty();

        if (entity.getCachedState().contains(StarkArmorStandBlock.FACING)) {
            state.facing = entity.getCachedState().get(StarkArmorStandBlock.FACING);
        }

        ItemStack ref = !chest.isEmpty() ? chest : (!head.isEmpty() ? head : (!legs.isEmpty() ? legs : boots));
        if (!ref.isEmpty()) {
            SuitData sd = ref.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
            state.suitData = sd;
            state.primaryColor = sd.getPrimaryColor();
            state.secondaryColor = sd.getSecondaryColor();
            ReactorData rd = chest.get(ModDataComponents.REACTOR_DATA);
            state.reactorTier = rd != null ? rd.getTier().getTier() : 3;
            state.glowColor = sd.customGlowRgb() >= 0 ? sd.getGlowColor()
                : (rd != null ? rd.getTier().getGlowColor() : sd.getGlowColor());
            state.suitScale = sd.getScale() == SuitScale.HULKBUSTER ? 1.25f : (sd.getScale() == SuitScale.HEAVY ? 1.08f : 0.94f);
        }
    }

    @Override
    public void render(StandRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (!state.hasHead && !state.hasChest && !state.hasLegs && !state.hasBoots) return;

        int light = state.lightmapCoordinates;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        int pri = state.primaryColor;
        int sec = state.secondaryColor;
        int glow = state.glowColor;

        matrices.push();
        matrices.translate(0.5, 0.21, 0.5);

        // Rotate smoothly to face the block's horizontal FACING direction!
        float yaw = switch (state.facing) {
            case NORTH -> 0f;
            case SOUTH -> 180f;
            case WEST -> 90f;
            case EAST -> 270f;
            default -> 0f;
        };
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));

        // Glowing cyan holographic ring on the pedestal deck beneath the suit
        queue.submitCustom(matrices, IronSuitMesh.emissiveLayer(), (entry, vc) -> {
            IronSuitMesh.octPrismY(entry, vc, 0f, 0f, -0.35f, -0.05f, 6.2f, glow, full);
        });

        // Flip Y into BipedEntityModel space (Y+ down, origin at shoulders = 24/16 above feet)
        matrices.scale(state.suitScale, state.suitScale, state.suitScale);
        matrices.translate(0.0, 24.0 / 16.0, 0.0);
        matrices.scale(1.0f, -1.0f, 1.0f);

        // Heroic Iron Man Hall of Armor Power Stance using the EXACT movie-accurate IronSuitMesh!
        if (state.hasHead) {
            matrices.push();
            IronSuitMesh.renderHead(matrices, queue, state.suitData, pri, sec, glow, light);
            matrices.pop();
        }
        if (state.hasChest) {
            matrices.push();
            IronSuitMesh.renderTorso(matrices, queue, state.suitData, state.reactorTier, pri, sec, glow, light);
            matrices.pop();

            // Right Arm (heroic slight outward angle)
            matrices.push();
            matrices.translate(-5.0 / 16.0, 2.0 / 16.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(7.5f));
            IronSuitMesh.renderArm(matrices, queue, state.suitData, true, pri, sec, glow, light);
            matrices.pop();

            // Left Arm (heroic slight outward angle)
            matrices.push();
            matrices.translate(5.0 / 16.0, 2.0 / 16.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-7.5f));
            IronSuitMesh.renderArm(matrices, queue, state.suitData, false, pri, sec, glow, light);
            matrices.pop();
        }
        if (state.hasLegs) {
            matrices.push();
            IronSuitMesh.renderPelvis(matrices, queue, pri, sec, light);
            matrices.pop();

            matrices.push();
            matrices.translate(-2.05 / 16.0, 12.0 / 16.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(2.5f));
            IronSuitMesh.renderThigh(matrices, queue, state.suitData, true, pri, sec, glow, light);
            matrices.pop();

            matrices.push();
            matrices.translate(2.05 / 16.0, 12.0 / 16.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-2.5f));
            IronSuitMesh.renderThigh(matrices, queue, state.suitData, false, pri, sec, glow, light);
            matrices.pop();
        }
        if (state.hasBoots) {
            matrices.push();
            matrices.translate(-2.05 / 16.0, 12.0 / 16.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(2.5f));
            IronSuitMesh.renderBoot(matrices, queue, state.suitData, true, pri, sec, glow, light);
            matrices.pop();

            matrices.push();
            matrices.translate(2.05 / 16.0, 12.0 / 16.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-2.5f));
            IronSuitMesh.renderBoot(matrices, queue, state.suitData, false, pri, sec, glow, light);
            matrices.pop();
        }

        matrices.pop();
    }
}
