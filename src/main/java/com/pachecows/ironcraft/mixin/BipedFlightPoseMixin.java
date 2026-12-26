package com.pachecows.ironcraft.mixin;

import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Multiplayer-Synced Movie-Accurate Iron Man & Superhero Flight Poses:
 * Applies to EVERY flying Iron Man player in the world (local + remote friends on multiplayer)!
 */
@Mixin(BipedEntityModel.class)
public abstract class BipedFlightPoseMixin<T extends BipedEntityRenderState> {
    @Shadow @Final public ModelPart head;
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
        if (client.world == null) return;

        PlayerEntity rendered = null;
        double bestSq = 4.0;
        for (PlayerEntity p : client.world.getPlayers()) {
            double dSq = p.squaredDistanceTo(state.x, state.y, state.z);
            if (dSq < bestSq) {
                bestSq = dSq;
                rendered = p;
            }
        }
        if (rendered == null) return;
        boolean airborne = !rendered.isOnGround() && (rendered.getAbilities().flying || rendered.getVelocity().y > -0.45 && !rendered.isTouchingWater());
        if (!airborne) return;

        int mode = Math.floorMod(suit.flightMode(), 3);
        if (rendered.isSprinting() && mode == SuitData.FLIGHT_NORMAL) {
            mode = SuitData.FLIGHT_FAST;
        }
        float time = (System.currentTimeMillis() % 6283L) * 0.0045f;
        float sway = (float) Math.sin(time) * 0.045f;

        if (rendered.isSneaking() && rendered.getVelocity().horizontalLength() > 0.35) {
            this.head.pitch = 0.12f;
            this.rightArm.pitch = -1.48f;
            this.leftArm.pitch = -1.48f;
            this.rightArm.roll = 0.28f;
            this.leftArm.roll = -0.28f;
            this.rightLeg.pitch = -0.38f;
            this.leftLeg.pitch = -0.22f;
            return;
        }

        if (mode == SuitData.FLIGHT_SUPERSONIC) {
            float vib = (float) Math.sin(time * 10.0f) * 0.022f;
            this.head.pitch = -1.18f;
            this.rightArm.pitch = -3.02f + vib;
            this.rightArm.roll = -0.06f;
            this.leftArm.pitch = 0.26f - vib;
            this.leftArm.roll = -0.14f;
            this.rightLeg.pitch = 0.08f + vib;
            this.leftLeg.pitch = 0.05f - vib;
            this.rightLeg.roll = 0.02f;
            this.leftLeg.roll = -0.02f;
        } else if (mode == SuitData.FLIGHT_FAST) {
            this.head.pitch = -1.08f;
            this.rightArm.pitch = 0.22f + sway * 0.4f;
            this.leftArm.pitch = 0.22f - sway * 0.4f;
            this.rightArm.roll = 0.18f;
            this.leftArm.roll = -0.18f;
            this.rightLeg.pitch = 0.08f + sway * 0.25f;
            this.leftLeg.pitch = 0.06f - sway * 0.25f;
            this.rightLeg.roll = 0.03f;
            this.leftLeg.roll = -0.03f;
        } else {
            this.rightArm.pitch = 0.28f + sway;
            this.leftArm.pitch = 0.28f - sway;
            this.rightArm.roll = 0.56f;
            this.leftArm.roll = -0.56f;
            this.rightLeg.pitch = 0.22f + sway * 0.4f;
            this.leftLeg.pitch = -0.44f - sway * 0.3f;
            this.rightLeg.roll = 0.08f;
            this.leftLeg.roll = -0.08f;
        }
    }
}
