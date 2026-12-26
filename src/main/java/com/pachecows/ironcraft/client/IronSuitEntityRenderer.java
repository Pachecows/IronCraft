package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.entity.IronMongerEntity;
import com.pachecows.ironcraft.entity.MarvelVillainEntity;
import com.pachecows.ironcraft.entity.SentrySuitEntity;
import com.pachecows.ironcraft.entity.UltronPrimeEntity;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitAlloy;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitPaint;
import com.pachecows.ironcraft.suit.SuitScale;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.RotationAxis;

import java.util.List;

/**
 * Movie-accurate 3D IronSuitMesh renderer for Sentry Suits, Iron Monger Boss, and Ultron Prime Boss!
 */
public class IronSuitEntityRenderer<T extends PathAwareEntity> extends EntityRenderer<T, IronSuitEntityRenderer.SuitEntityState> {
    private static final SuitData IRON_MONGER_LOOK = new SuitData(
        "Iron Monger", SuitAlloy.VIBRANIUM_STEEL.getId(), SuitPaint.WAR_MACHINE.getId(), SuitScale.HULKBUSTER.getId(),
        List.of(SuitWeapon.MICRO_MISSILES.getId(), SuitWeapon.SHOULDER_MINIGUN.getId()),
        List.of(SuitAbility.HULKBUSTER_SERVOS.getId()), 0, false, false, false, false, 0x475569, 0x334155, 0x38BDF8, 0);

    private static final SuitData ULTRON_LOOK = new SuitData(
        "Ultron Prime", SuitAlloy.NANOTECH.getId(), SuitPaint.SUPERIOR_CHROME.getId(), SuitScale.HEAVY.getId(),
        List.of(SuitWeapon.UNIBEAM.getId()), List.of(SuitAbility.FLIGHT.getId()),
        0, true, false, false, false, 0xCBD5E1, 0x64748B, 0xFF1E1E, 0);

    private static final SuitData WHIPLASH_LOOK = new SuitData(
        "Whiplash", SuitAlloy.SCRAP_IRON.getId(), SuitPaint.STEALTH_BLACK.getId(), SuitScale.STANDARD.getId(),
        List.of(SuitWeapon.ENERGY_BLADE.getId()), List.of(),
        0, false, false, false, false, 0x262C36, 0x64748B, 0x38BDF8, 0);

    private static final SuitData DYNAMO_LOOK = new SuitData(
        "Crimson Dynamo", SuitAlloy.VIBRANIUM_STEEL.getId(), SuitPaint.HULKBUSTER.getId(), SuitScale.HULKBUSTER.getId(),
        List.of(SuitWeapon.SONIC_DISRUPTOR.getId()), List.of(SuitAbility.HULKBUSTER_SERVOS.getId()),
        0, false, false, false, false, 0x991B1B, 0xFACC15, 0xFDE047, 0);

    private static final SuitData TITANIUM_LOOK = new SuitData(
        "Titanium Man", SuitAlloy.VIBRANIUM_STEEL.getId(), SuitPaint.HULKBUSTER.getId(), SuitScale.HULKBUSTER.getId(),
        List.of(SuitWeapon.PLASMA_CANNON.getId()), List.of(SuitAbility.HULKBUSTER_SERVOS.getId()),
        0, false, false, false, false, 0x15803D, 0x334155, 0x4ADE80, 0);

    private static final SuitData MANDARIN_LOOK = new SuitData(
        "The Mandarin", SuitAlloy.URU_ENCHANTED.getId(), SuitPaint.GODKILLER_URU.getId(), SuitScale.STANDARD.getId(),
        List.of(SuitWeapon.TEN_RINGS_BEAM.getId()), List.of(),
        0, true, false, false, false, 0x065F46, 0xEAB308, 0xC084FC, 0);

    private static final SuitData INFINITE_ULTRON_LOOK = new SuitData(
        "Infinite Ultron", SuitAlloy.MYSTERIUM.getId(), SuitPaint.GODKILLER_URU.getId(), SuitScale.HEAVY.getId(),
        List.of(SuitWeapon.BIFROST_BEAM.getId()), List.of(SuitAbility.FLIGHT.getId()),
        0, true, false, false, false, 0xE2E8F0, 0xFACC15, 0xE879F9, 0);

    public static class SuitEntityState extends EntityRenderState {
        public SuitData suitData = SuitData.DEFAULT;
        public float bodyYaw = 0f;
        public float scale = 1.0f;
        public int reactorTier = 3;
    }

    public IronSuitEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public SuitEntityState createRenderState() {
        return new SuitEntityState();
    }

    @Override
    public void updateRenderState(T entity, SuitEntityState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        state.bodyYaw = entity.getYaw(tickProgress);
        if (entity instanceof SentrySuitEntity sentry) {
            state.suitData = sentry.getSuitData().withFlight(true);
            state.scale = state.suitData.getScale() == SuitScale.HULKBUSTER ? 1.55f
                : (state.suitData.getScale() == SuitScale.HEAVY ? 1.15f : 0.96f);
            state.reactorTier = 4;
        } else if (entity instanceof IronMongerEntity) {
            state.suitData = IRON_MONGER_LOOK;
            state.scale = 1.55f;
            state.reactorTier = 2;
        } else if (entity instanceof UltronPrimeEntity) {
            state.suitData = ULTRON_LOOK;
            state.scale = 1.18f;
            state.reactorTier = 4;
        } else if (entity instanceof MarvelVillainEntity mv) {
            switch (mv.getKind()) {
                case WHIPLASH -> { state.suitData = WHIPLASH_LOOK; state.scale = 1.0f; state.reactorTier = 2; }
                case CRIMSON_DYNAMO -> { state.suitData = DYNAMO_LOOK; state.scale = 1.38f; state.reactorTier = 3; }
                case TITANIUM_MAN -> { state.suitData = TITANIUM_LOOK; state.scale = 1.48f; state.reactorTier = 3; }
                case MANDARIN -> { state.suitData = MANDARIN_LOOK; state.scale = 1.04f; state.reactorTier = 5; }
                case INFINITE_ULTRON -> { state.suitData = INFINITE_ULTRON_LOOK; state.scale = 1.38f; state.reactorTier = 5; }
            }
        }
    }

    @Override
    public void render(SuitEntityState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        int light = state.light;
        SuitData sd = state.suitData;
        int pri = sd.getPrimaryColor();
        int sec = sd.getSecondaryColor();
        int glow = sd.getGlowColor();

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f - state.bodyYaw));
        matrices.scale(state.scale, state.scale, state.scale);
        matrices.translate(0.0, 24.0 / 16.0, 0.0);
        matrices.scale(1.0f, -1.0f, 1.0f);

        IronSuitMesh.renderHead(matrices, queue, sd, pri, sec, glow, light);
        IronSuitMesh.renderTorso(matrices, queue, sd, state.reactorTier, pri, sec, glow, light);
        IronSuitMesh.renderPelvis(matrices, queue, pri, sec, light);

        matrices.push();
        matrices.translate(-5.0 / 16.0, 2.0 / 16.0, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(10f));
        IronSuitMesh.renderArm(matrices, queue, sd, true, pri, sec, glow, light);
        matrices.pop();

        matrices.push();
        matrices.translate(5.0 / 16.0, 2.0 / 16.0, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-10f));
        IronSuitMesh.renderArm(matrices, queue, sd, false, pri, sec, glow, light);
        matrices.pop();

        matrices.push();
        matrices.translate(-2.05 / 16.0, 12.0 / 16.0, 0.0);
        IronSuitMesh.renderThigh(matrices, queue, sd, true, pri, sec, glow, light);
        IronSuitMesh.renderBoot(matrices, queue, sd, true, pri, sec, glow, light);
        matrices.pop();

        matrices.push();
        matrices.translate(2.05 / 16.0, 12.0 / 16.0, 0.0);
        IronSuitMesh.renderThigh(matrices, queue, sd, false, pri, sec, glow, light);
        IronSuitMesh.renderBoot(matrices, queue, sd, false, pri, sec, glow, light);
        matrices.pop();

        matrices.pop();
        super.render(state, matrices, queue, cameraState);
    }
}
