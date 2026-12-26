package com.pachecows.ironcraft.mixin;

import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Multiplayer-Synced Whole-Body Horizontal Iron Man Flight Tilt & Turn Banking:
 * Tracks smooth pitch & bank angles per-player so EVERY friend on a server sees each other flying horizontally!
 */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerFlightTiltMixin {
    @Unique
    private static final Map<UUID, float[]> IRONCRAFT_FLIGHT_ANGLES = new ConcurrentHashMap<>();

    @Inject(
        method = "setupTransforms(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;FF)V",
        at = @At("TAIL")
    )
    private void ironcraft$tiltWholeBodyInFlight(PlayerEntityRenderState state, MatrixStack matrices, float bodyYaw, float baseHeight, CallbackInfo ci) {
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

        ItemStack chest = state.equippedChestStack;
        boolean airborne = !rendered.isOnGround() && (rendered.getAbilities().flying || rendered.getVelocity().y > -0.45 && !rendered.isTouchingWater());
        boolean flyingSuit = chest != null && chest.getItem() instanceof ModularArmorItem
            && chest.get(ModDataComponents.SUIT_DATA) != null
            && chest.get(ModDataComponents.SUIT_DATA).flightEnabled()
            && airborne;

        float targetPitch = 0.0f;
        float targetBank = 0.0f;

        if (flyingSuit) {
            SuitData suit = chest.get(ModDataComponents.SUIT_DATA);
            int mode = Math.floorMod(suit.flightMode(), 3);
            double horizSpeed = rendered.getVelocity().horizontalLength();
            if (rendered.isSprinting() && mode == SuitData.FLIGHT_NORMAL) mode = SuitData.FLIGHT_FAST;

            float yawDiff = MathHelper.clamp((rendered.getYaw() - rendered.lastYaw) * 2.4f, -32.0f, 32.0f);

            if (rendered.isSneaking() && horizSpeed > 0.35) {
                targetPitch = -18.0f;
                targetBank = 0.0f;
            } else if (mode == SuitData.FLIGHT_SUPERSONIC) {
                float lookTilt = MathHelper.clamp(rendered.getPitch() * 0.45f, -24.0f, 24.0f);
                targetPitch = 84.0f + lookTilt;
                targetBank = yawDiff * 1.15f;
            } else if (mode == SuitData.FLIGHT_FAST) {
                float lookTilt = MathHelper.clamp(rendered.getPitch() * 0.40f, -22.0f, 22.0f);
                targetPitch = (horizSpeed > 0.12 ? 78.0f : 32.0f) + lookTilt;
                targetBank = yawDiff * 0.85f;
            } else {
                targetPitch = horizSpeed > 0.15 ? 20.0f : 6.0f;
                targetBank = yawDiff * 0.35f;
            }
        }

        float[] cur = IRONCRAFT_FLIGHT_ANGLES.computeIfAbsent(rendered.getUuid(), k -> new float[]{0f, 0f});
        cur[0] = MathHelper.lerp(0.16f, cur[0], targetPitch);
        cur[1] = MathHelper.lerp(0.18f, cur[1], targetBank);

        if (Math.abs(cur[0]) > 0.25f || Math.abs(cur[1]) > 0.25f) {
            matrices.translate(0.0, 0.9, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-cur[0]));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(cur[1]));
            matrices.translate(0.0, -0.9, 0.0);
        }
    }
}
