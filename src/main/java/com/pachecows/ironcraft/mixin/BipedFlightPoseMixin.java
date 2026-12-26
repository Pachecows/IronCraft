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

/**
 * Movie-accurate Iron Man & Superhero Flight Poses:
 * - Normal Hover: Dynamic upright hover stance with outward stabilizing palms & heroic bent knee!
 * - Fast Cruise: Classic horizontal Iron Man torpedo pose with BOTH arms swept straight back & head looking ahead!
 * - Supersonic Mach: Superhero fist-forward pose (right fist punching straight ahead, left arm swept back)!
 * - Air-Brake (Sneak): Upright retro-thrust pose with both palms thrust forward!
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
        boolean airborne = client.player != null && !client.player.isOnGround() && client.player.getAbilities().flying;
        if (!airborne) return;

        int mode = Math.floorMod(suit.flightMode(), 3);
        if (client.player.isSprinting() && mode == SuitData.FLIGHT_NORMAL) {
            mode = SuitData.FLIGHT_FAST;
        }
        float time = (System.currentTimeMillis() % 6283L) * 0.0045f;
        float sway = (float) Math.sin(time) * 0.045f;

        // Air-Brake Retro-Thruster Pose when sneaking mid-flight!
        if (client.player.isSneaking() && client.player.getVelocity().horizontalLength() > 0.35) {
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
            // SUPERSONIC MACH SUPERHERO POSE: Right fist punching straight ahead, left arm swept back!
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
            // CLASSIC HORIZONTAL IRON MAN TORPEDO POSE: Head looking forward, BOTH arms swept straight back!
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
            // HEROIC UPRIGHT HOVER POSE: Outward stabilizing palms & iconic bent knee!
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
