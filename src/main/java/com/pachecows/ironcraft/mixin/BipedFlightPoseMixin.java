package com.pachecows.ironcraft.mixin;

import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedFlightPoseMixin<T extends BipedEntityRenderState> {
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At("TAIL"))
    private void ironcraft$applyIronManFlightPose(T state, CallbackInfo ci) {
        ItemStack chest = state.equippedChestStack;
        if (chest == null || !(chest.getItem() instanceof ModularArmorItem)) return;
        SuitData suit = chest.get(ModDataComponents.SUIT_DATA);
        if (suit == null || !suit.flightEnabled()) return;

        var client = MinecraftClient.getInstance();
        boolean airborne = client.player != null && !client.player.isOnGround() && client.player.getAbilities().flying;
        if (!airborne) return;

        boolean boosting = client.player.isSprinting();
        float time = (System.currentTimeMillis() % 6283L) * 0.004f;
        float hoverSway = (float) Math.sin(time) * 0.04f;

        if (boosting) {
            // Supersonic streamlined Iron Man jet pose
            this.rightArm.pitch = 0.55f + hoverSway;
            this.leftArm.pitch = 0.55f - hoverSway;
            this.rightArm.roll = 0.22f;
            this.leftArm.roll = -0.22f;
            this.rightLeg.pitch = 0.35f;
            this.leftLeg.pitch = 0.30f;
            this.rightLeg.roll = 0.03f;
            this.leftLeg.roll = -0.03f;
        } else {
            // Iconic Iron Man hovering repulsor-stabilizer pose (arms angled slightly out & back)
            this.rightArm.pitch = 0.28f + hoverSway;
            this.leftArm.pitch = 0.28f - hoverSway;
            this.rightArm.roll = 0.36f;
            this.leftArm.roll = -0.36f;
            this.rightLeg.pitch = 0.14f + hoverSway * 0.5f;
            this.leftLeg.pitch = 0.08f - hoverSway * 0.5f;
            this.rightLeg.roll = 0.05f;
            this.leftLeg.roll = -0.05f;
        }
    }
}
