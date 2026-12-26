package com.pachecows.ironcraft.mixin;

import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Smoothly tilts the ENTIRE player body into a full horizontal Iron Man torpedo / Mach flight pose
 * with dynamic turn-banking roll!
 */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerFlightTiltMixin {
    @Unique
    private static float ironcraft$smoothPitchDeg = 0.0f;
    @Unique
    private static float ironcraft$smoothBankDeg = 0.0f;

    @Inject(
        method = "setupTransforms(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;FF)V",
        at = @At("TAIL")
    )
    private void ironcraft$tiltWholeBodyInFlight(PlayerEntityRenderState state, MatrixStack matrices, float bodyYaw, float baseHeight, CallbackInfo ci) {
        var client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ItemStack chest = state.equippedChestStack;
        boolean flyingSuit = chest != null && chest.getItem() instanceof ModularArmorItem
            && chest.get(ModDataComponents.SUIT_DATA) != null
            && chest.get(ModDataComponents.SUIT_DATA).flightEnabled()
            && !client.player.isOnGround() && client.player.getAbilities().flying;

        float targetPitch = 0.0f;
        float targetBank = 0.0f;

        if (flyingSuit) {
            SuitData suit = chest.get(ModDataComponents.SUIT_DATA);
            int mode = Math.floorMod(suit.flightMode(), 3);
            double horizSpeed = client.player.getVelocity().horizontalLength();
            if (client.player.isSprinting() && mode == SuitData.FLIGHT_NORMAL) mode = SuitData.FLIGHT_FAST;

            float yawDiff = MathHelper.clamp((client.player.getYaw() - client.player.lastYaw) * 2.4f, -32.0f, 32.0f);

            if (client.player.isSneaking() && horizSpeed > 0.35) {
                // Air-Brake upright retro-thrust lean back
                targetPitch = -18.0f;
                targetBank = 0.0f;
            } else if (mode == SuitData.FLIGHT_SUPERSONIC) {
                // Full horizontal Supersonic Mach torpedo + climb/dive pitch tracking!
                float lookTilt = MathHelper.clamp(client.player.getPitch() * 0.45f, -24.0f, 24.0f);
                targetPitch = 84.0f + lookTilt;
                targetBank = yawDiff * 1.15f;
            } else if (mode == SuitData.FLIGHT_FAST) {
                // Classic Horizontal Iron Man Jet Flight (Image 2!)
                float lookTilt = MathHelper.clamp(client.player.getPitch() * 0.40f, -22.0f, 22.0f);
                targetPitch = (horizSpeed > 0.12 ? 78.0f : 32.0f) + lookTilt;
                targetBank = yawDiff * 0.85f;
            } else {
                // Upright Heroic Hover Stance (Image 3!) — leans forward gently when cruising
                targetPitch = horizSpeed > 0.15 ? 20.0f : 6.0f;
                targetBank = yawDiff * 0.35f;
            }
        }

        ironcraft$smoothPitchDeg = MathHelper.lerp(0.16f, ironcraft$smoothPitchDeg, targetPitch);
        ironcraft$smoothBankDeg = MathHelper.lerp(0.18f, ironcraft$smoothBankDeg, targetBank);

        if (Math.abs(ironcraft$smoothPitchDeg) > 0.25f || Math.abs(ironcraft$smoothBankDeg) > 0.25f) {
            matrices.translate(0.0, 0.9, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-ironcraft$smoothPitchDeg));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ironcraft$smoothBankDeg));
            matrices.translate(0.0, -0.9, 0.0);
        }
    }
}
