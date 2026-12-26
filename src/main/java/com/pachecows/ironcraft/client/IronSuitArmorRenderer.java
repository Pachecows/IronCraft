package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.SuitData;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class IronSuitArmorRenderer implements ArmorRenderer {
    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, ItemStack stack,
                       BipedEntityRenderState state, EquipmentSlot slot, int light,
                       BipedEntityModel<BipedEntityRenderState> contextModel) {
        ItemStack chest = state.equippedChestStack;
        SuitData suit = !chest.isEmpty() && chest.get(ModDataComponents.SUIT_DATA) != null
            ? chest.get(ModDataComponents.SUIT_DATA)
            : stack.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
        ReactorData reactor = !chest.isEmpty() ? chest.get(ModDataComponents.REACTOR_DATA) : null;
        if (reactor == null && net.minecraft.client.MinecraftClient.getInstance().player != null) {
            reactor = com.pachecows.ironcraft.reactor.PlayerReactorManager.get(net.minecraft.client.MinecraftClient.getInstance().player);
        }

        int pri = suit.getPrimaryColor();
        int sec = suit.getSecondaryColor();
        int glow = SuitFinishManager.applyGlow(suit.customGlowRgb() >= 0 ? suit.getGlowColor()
            : (reactor != null ? reactor.getTier().getGlowColor() : suit.getGlowColor()));
        int reactorTier = reactor != null ? reactor.getTier().getTier() : 1;

        switch (slot) {
            case HEAD -> {
                matrices.push();
                contextModel.head.applyTransform(matrices);
                if (stack.isOf(com.pachecows.ironcraft.registry.ModItems.EDITH_GLASSES)) {
                    IronSuitMesh.renderEdithGlasses(matrices, queue, light);
                } else {
                    IronSuitMesh.renderHead(matrices, queue, suit, pri, sec, glow, light);
                }
                matrices.pop();
            }
            case CHEST -> {
                matrices.push();
                contextModel.body.applyTransform(matrices);
                IronSuitMesh.renderTorso(matrices, queue, suit, reactorTier, pri, sec, glow, light);
                matrices.pop();

                matrices.push();
                contextModel.rightArm.applyTransform(matrices);
                IronSuitMesh.renderArm(matrices, queue, suit, true, pri, sec, glow, light);
                matrices.pop();

                matrices.push();
                contextModel.leftArm.applyTransform(matrices);
                IronSuitMesh.renderArm(matrices, queue, suit, false, pri, sec, glow, light);
                matrices.pop();
            }
            case LEGS -> {
                matrices.push();
                contextModel.body.applyTransform(matrices);
                IronSuitMesh.renderPelvis(matrices, queue, pri, sec, light);
                matrices.pop();

                matrices.push();
                contextModel.rightLeg.applyTransform(matrices);
                IronSuitMesh.renderThigh(matrices, queue, suit, true, pri, sec, glow, light);
                matrices.pop();

                matrices.push();
                contextModel.leftLeg.applyTransform(matrices);
                IronSuitMesh.renderThigh(matrices, queue, suit, false, pri, sec, glow, light);
                matrices.pop();
            }
            case FEET -> {
                matrices.push();
                contextModel.rightLeg.applyTransform(matrices);
                IronSuitMesh.renderBoot(matrices, queue, suit, true, pri, sec, glow, light);
                matrices.pop();

                matrices.push();
                contextModel.leftLeg.applyTransform(matrices);
                IronSuitMesh.renderBoot(matrices, queue, suit, false, pri, sec, glow, light);
                matrices.pop();
            }
            default -> {}
        }
    }
}
