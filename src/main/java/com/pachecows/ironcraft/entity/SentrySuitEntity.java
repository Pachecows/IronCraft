package com.pachecows.ironcraft.entity;

import com.pachecows.ironcraft.block.StarkArmorStandBlockEntity;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

/**
 * Autonomous J.A.R.V.I.S. Sentry Mode Iron Man Suit (House Party Protocol — Iron Man 3)!
 * Follows its owner, hovers, and blasts nearby hostiles with 3D Repulsors & Micro-Missiles.
 */
public class SentrySuitEntity extends PathAwareEntity {
    public static final int FORM_V_ESCORT = 0;
    public static final int FORM_PERIMETER = 1;
    public static final int FORM_HUNTER = 2;
    private static final java.util.Map<UUID, Integer> OWNER_FORMATIONS = new java.util.concurrent.ConcurrentHashMap<>();

    public static int cycleFormation(UUID owner) {
        int next = (OWNER_FORMATIONS.getOrDefault(owner, 0) + 1) % 3;
        OWNER_FORMATIONS.put(owner, next);
        return next;
    }

    public static String getFormationName(int form) {
        return switch (Math.floorMod(form, 3)) {
            case FORM_PERIMETER -> "PERIMETER GUARD";
            case FORM_HUNTER -> "HUNTER-KILLER";
            default -> "V-FORMATION ESCORT";
        };
    }

    private UUID ownerId;
    private BlockPos homeStand;
    private int attackCooldown = 0;

    public SentrySuitEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.MAX_HEALTH, 80.0)
            .add(EntityAttributes.ARMOR, 16.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.35)
            .add(EntityAttributes.ATTACK_DAMAGE, 10.0)
            .add(EntityAttributes.FOLLOW_RANGE, 32.0);
    }

    public void configure(UUID ownerId, BlockPos homeStand, ItemStack[] armorPieces) {
        this.ownerId = ownerId;
        this.homeStand = homeStand;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            this.equipStack(slots[i], armorPieces[i].copy());
        }
        SuitData sd = getSuitData();
        this.setCustomName(Text.literal("SENTRY // " + sd.suitName()).formatted(Formatting.AQUA));
        this.setCustomNameVisible(true);
    }

    public SuitData getSuitData() {
        ItemStack chest = this.getEquippedStack(EquipmentSlot.CHEST);
        return chest.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) return;
        ServerWorld world = (ServerWorld) this.getEntityWorld();

        if (attackCooldown > 0) attackCooldown--;

        // Hover thruster sparks
        if (this.age % 3 == 0) {
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.15, 0.05, 0.15, 0.02);
        }

        // Follow owner in Tactical Formation or orbit home stand!
        PlayerEntity owner = ownerId != null ? world.getPlayerByUuid(ownerId) : null;
        int formation = ownerId != null ? OWNER_FORMATIONS.getOrDefault(ownerId, FORM_V_ESCORT) : FORM_PERIMETER;

        // Autonomous Wingman Auto-Rescue: if owner falls dangerously without a suit, fly onto them!
        if (homeStand == null && owner instanceof net.minecraft.server.network.ServerPlayerEntity sp
            && sp.fallDistance >= 9.0f && com.pachecows.ironcraft.suit.SuitHelper.getChestplate(sp).isEmpty()) {
            if (equipOntoOwner(sp)) {
                sp.fallDistance = 0f;
                ModSounds.playSuitDeploy(world, sp.getX(), sp.getY(), sp.getZ());
                sp.sendMessage(Text.literal("J.A.R.V.I.S.: Autonomous Wingman intercepted your fall!").formatted(Formatting.AQUA), true);
                return;
            }
        }

        Vec3d anchor;
        if (formation == FORM_PERIMETER && homeStand != null) {
            double ang = (this.age * 0.04) + (this.getId() % 6);
            anchor = Vec3d.ofCenter(homeStand).add(Math.cos(ang) * 7.0, 2.5, Math.sin(ang) * 7.0);
        } else if (owner != null) {
            // V-Formation Escort offset behind and beside the owner!
            Vec3d look = owner.getRotationVec(1.0f).multiply(1, 0, 1);
            if (look.lengthSquared() < 0.01) look = new Vec3d(0, 0, 1);
            look = look.normalize();
            Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize();
            int slot = (this.getId() % 6) + 1;
            double side = (slot % 2 == 0 ? 1.0 : -1.0) * (2.6 + (slot / 2) * 2.2);
            double back = 2.4 + (slot / 2) * 2.0;
            anchor = owner.getEntityPos().add(0, 2.2, 0).subtract(look.multiply(back)).add(right.multiply(side));
        } else {
            anchor = homeStand != null ? Vec3d.ofCenter(homeStand).add(0, 2.0, 0) : this.getEntityPos();
        }

        // Scan radius expands in Hunter-Killer formation!
        double scanRange = formation == FORM_HUNTER ? 96.0 : (formation == FORM_PERIMETER ? 36.0 : 52.0);
        Box scan = Box.of(this.getEntityPos(), scanRange, 28.0, scanRange);
        List<HostileEntity> hostiles = world.getEntitiesByClass(HostileEntity.class, scan, LivingEntity::isAlive);
        HostileEntity target = hostiles.isEmpty() ? null : hostiles.get(0);

        if (target != null) {
            this.getLookControl().lookAt(target, 30f, 30f);
            Vec3d desired = target.getEntityPos().add(0, 3.0, 0);
            double dist = this.squaredDistanceTo(target);
            if (dist > 100.0) {
                Vec3d move = desired.subtract(this.getEntityPos()).normalize().multiply(0.32);
                this.setVelocity(this.getVelocity().lerp(move, 0.2));
            } else {
                this.setVelocity(this.getVelocity().multiply(0.85));
            }

            if (attackCooldown <= 0 && dist < 30.0 * 30.0) {
                SuitData sd = getSuitData();
                int glow = sd.getGlowColor();
                Vec3d start = this.getEyePos();
                Vec3d end = target.getEyePos();
                SuitCombatHandler.broadcastVisual(world, SuitWeapon.REPULSOR, start, end, glow, 8);
                ModSounds.playRepulsor(world, start.x, start.y, start.z);
                float sentryDmg = 10.0f * (ownerId != null ? com.pachecows.ironcraft.suit.SuitAiManager.getSentryDamageMultiplier(ownerId) : 1.0f);
                target.damage(world, world.getDamageSources().mobAttack(this), sentryDmg);
                attackCooldown = 18;
            }
        } else {
            double distToAnchor = this.getEntityPos().squaredDistanceTo(anchor);
            if (distToAnchor > 12.0) {
                Vec3d move = anchor.subtract(this.getEntityPos()).normalize().multiply(0.35);
                this.setVelocity(this.getVelocity().lerp(move, 0.18));
            } else {
                this.setVelocity(this.getVelocity().multiply(0.82).add(0, Math.sin(this.age * 0.1) * 0.015, 0));
            }
        }
    }

    public boolean equipOntoOwner(net.minecraft.server.network.ServerPlayerEntity player) {
        if (ownerId != null && !ownerId.equals(player.getUuid())) return false;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            ItemStack piece = this.getEquippedStack(slots[i]).copy();
            if (!piece.isEmpty()) {
                ItemStack prev = player.getEquippedStack(slots[i]).copy();
                player.equipStack(slots[i], piece);
                if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) {
                    player.dropItem(prev, false);
                }
            }
        }
        this.discard();
        return true;
    }

    public void recallNow(PlayerEntity player) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean docked = false;
        if (homeStand != null && this.getEntityWorld().getBlockEntity(homeStand) instanceof StarkArmorStandBlockEntity stand && stand.isEmpty()) {
            for (int i = 0; i < 4; i++) stand.setPiece(i, this.getEquippedStack(slots[i]).copy());
            docked = true;
        }
        if (!docked && player != null) {
            for (int i = 0; i < 4; i++) {
                ItemStack s = this.getEquippedStack(slots[i]).copy();
                if (!s.isEmpty() && !player.getInventory().insertStack(s)) player.dropItem(s, false);
            }
        }
        ModSounds.playSuitDeploy(this.getEntityWorld(), this.getX(), this.getY(), this.getZ());
        this.discard();
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getEntityWorld().isClient() && player.isSneaking()) {
            recallNow(player);
            player.sendMessage(Text.literal("Sentry Suit recalled to Hall of Armor.").formatted(Formatting.AQUA), true);
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }
}
