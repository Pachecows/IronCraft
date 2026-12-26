package com.pachecows.ironcraft.entity;

import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Ultron Prime Boss (Avengers: Age of Ultron) — Vibranium-armored AI firing crimson plasma beams!
 */
public class UltronPrimeEntity extends HostileEntity {
    private final ServerBossBar bossBar = new ServerBossBar(
        Text.literal("ULTRON PRIME — Vibranium Core"), BossBar.Color.RED, BossBar.Style.NOTCHED_12);
    private int beamCooldown = 30;
    private boolean phase2 = false;

    public UltronPrimeEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 250;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 340.0)
            .add(EntityAttributes.ARMOR, 18.0)
            .add(EntityAttributes.ATTACK_DAMAGE, 16.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.75)
            .add(EntityAttributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.25, false));
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.9));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 28.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) return;
        ServerWorld sw = (ServerWorld) this.getEntityWorld();
        float pct = this.getHealth() / this.getMaxHealth();
        bossBar.setPercent(pct);

        // PHASE 2 ("AGE OF ULTRON" at <50% HP): Faster beams + Speed II + Shockwave!
        if (!phase2 && pct <= 0.50f) {
            phase2 = true;
            bossBar.setName(Text.literal("ULTRON PRIME — PHASE II: AGE OF ULTRON"));
            this.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SPEED, 6000, 1));
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.EMP_PULSE, this.getEntityPos().add(0, 1, 0), this.getEntityPos().add(0, 2, 0), 0xEF4444, 24);
            ModSounds.playEmp(sw, this.getX(), this.getY(), this.getZ());
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            beamCooldown--;
            if (beamCooldown <= 0 && this.squaredDistanceTo(target) < 42.0 * 42.0) {
                Vec3d start = this.getEyePos();
                Vec3d end = target.getEyePos();
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.UNIBEAM, start, end, 0xFF1E1E, 14);
                ModSounds.playUnibeam(sw, start.x, start.y, start.z);
                target.damage(sw, sw.getDamageSources().mobAttack(this), phase2 ? 19.0f : 14.0f);
                beamCooldown = phase2 ? 26 : 42;
            }
        }
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bossBar.removePlayer(player);
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        super.onDeath(damageSource);
        if (this.getEntityWorld() instanceof ServerWorld sw) {
            this.dropStack(sw, new ItemStack(ModItems.NANOTECH_CLUSTER, 3));
            this.dropStack(sw, new ItemStack(ModItems.VIBRANIUM_INGOT, 4));
            this.dropStack(sw, new ItemStack(ModItems.ARC_REACTOR_NANOTECH));
        }
    }
}
