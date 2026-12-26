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

        int mode = Math.floorMod(suit.flightMode(), 3);
        if (client.player.isSprinting() && mode == SuitData.FLIGHT_NORMAL) {
            mode = SuitData.FLIGHT_FAST;
        }
        float time = (System.currentTimeMillis() % 6283L) * 0.004f;
        float hoverSway = (float) Math.sin(time) * 0.04f;

        // Dynamic Air-Brake Retro-Thruster Pose when sneaking mid-flight!
        if (client.player.isSneaking() && client.player.getVelocity().horizontalLength() > 0.35) {
            this.body.pitch = -0.22f;
            this.rightArm.pitch = -1.45f;
            this.leftArm.pitch = -1.45f;
            this.rightArm.roll = 0.25f;
            this.leftArm.roll = -0.25f;
            this.rightLeg.pitch = -0.35f;
            this.leftLeg.pitch = -0.25f;
            return;
        }

        // Dynamic Aerodynamic Turn-Banking Roll!
        float yawDiff = net.minecraft.util.math.MathHelper.clamp((client.player.getYaw() - client.player.lastYaw) * 0.04f, -0.35f, 0.35f);

        if (mode == SuitData.FLIGHT_SUPERSONIC) {
            // SUPERSONIC MACH POSE: Streamlined horizontal dive + dynamic turn banking!
            float vib = (float) Math.sin(time * 9.0f) * 0.025f;
            this.body.pitch = 0.58f;
            this.body.roll = yawDiff * 1.2f;
            this.rightArm.pitch = -2.85f + vib;
            this.rightArm.roll = -0.10f + yawDiff;
            this.leftArm.pitch = 0.95f - vib;
            this.leftArm.roll = -0.18f + yawDiff;
            this.rightLeg.pitch = 0.72f + vib;
            this.leftLeg.pitch = 0.70f - vib;
            this.rightLeg.roll = 0.02f;
            this.leftLeg.roll = -0.02f;
        } else if (mode == SuitData.FLIGHT_FAST) {
            // FAST JET CRUISE POSE: Agile forward-leaning jet stance with turn banking!
            this.body.pitch = 0.32f;
            this.body.roll = yawDiff * 0.85f;
            this.rightArm.pitch = 0.72f + hoverSway;
            this.leftArm.pitch = 0.72f - hoverSway;
            this.rightArm.roll = 0.24f + yawDiff * 0.5f;
            this.leftArm.roll = -0.24f + yawDiff * 0.5f;
            this.rightLeg.pitch = 0.45f;
            this.leftLeg.pitch = 0.40f;
            this.rightLeg.roll = 0.04f;
            this.leftLeg.roll = -0.04f;
        } else {
            // NORMAL HOVER POSE: Classic upright Iron Man repulsor-stabilizer hover!
            this.rightArm.pitch = 0.24f + hoverSway;
            this.leftArm.pitch = 0.24f - hoverSway;
            this.rightArm.roll = 0.42f;
            this.leftArm.roll = -0.42f;
            this.rightLeg.pitch = 0.14f + hoverSway * 0.5f;
            this.leftLeg.pitch = 0.08f - hoverSway * 0.5f;
            this.rightLeg.roll = 0.06f;
            this.leftLeg.roll = -0.06f;
        }
    }
}
