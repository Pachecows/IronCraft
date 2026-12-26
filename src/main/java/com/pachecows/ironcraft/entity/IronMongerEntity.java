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
 * Obadiah Stane's Iron Monger Boss (Iron Man 2008) — Giant gunmetal mech with rockets & heavy slams!
 */
public class IronMongerEntity extends HostileEntity {
    private final ServerBossBar bossBar = new ServerBossBar(
        Text.literal("IRON MONGER — Obadiah Stane"), BossBar.Color.BLUE, BossBar.Style.NOTCHED_10);
    private int rangedCooldown = 40;
    private boolean phase2 = false;

    public IronMongerEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 150;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 260.0)
            .add(EntityAttributes.ARMOR, 14.0)
            .add(EntityAttributes.ATTACK_DAMAGE, 14.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.25)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.85)
            .add(EntityAttributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) return;
        ServerWorld sw = (ServerWorld) this.getEntityWorld();
        float pct = this.getHealth() / this.getMaxHealth();
        bossBar.setPercent(pct);

        // PHASE 2 ("OVERHEATED BERSERK" at <50% HP): Strength II, Speed I, fiery smoke & rapid rockets!
        if (!phase2 && pct <= 0.50f) {
            phase2 = true;
            bossBar.setName(Text.literal("IRON MONGER — PHASE II: OVERHEATED BERSERK"));
            this.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.STRENGTH, 6000, 1));
            this.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SPEED, 6000, 0));
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.EMP_PULSE, this.getEntityPos().add(0, 1, 0), this.getEntityPos().add(0, 2, 0), 0xF97316, 22);
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            rangedCooldown--;
            if (rangedCooldown <= 0 && this.squaredDistanceTo(target) > 25.0) {
                Vec3d start = this.getEyePos();
                Vec3d end = target.getEyePos();
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.MICRO_MISSILES, start, end, 0xFF6B00, 12);
                SuitCombatHandler.broadcastVisual(sw, SuitWeapon.MICRO_MISSILES, end, end, 0xFF6B00, 24);
                ModSounds.playMissile(sw, start.x, start.y, start.z);
                target.damage(sw, sw.getDamageSources().mobAttack(this), phase2 ? 15.0f : 11.0f);
                rangedCooldown = phase2 ? 32 : 55;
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
            this.dropStack(sw, new ItemStack(ModItems.ARC_REACTOR_MARK_II));
            this.dropStack(sw, new ItemStack(ModItems.VIBRANIUM_INGOT, 3));
            this.dropStack(sw, new ItemStack(ModItems.MOD_OVERCLOCK_CORE));
        }
    }
}
