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
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MarvelVillainEntity extends HostileEntity {
    public enum VillainKind {
        WHIPLASH("WHIPLASH — Ivan Vanko", BossBar.Color.BLUE, 220.0, 12.0, 13.0, 0.31, 0x38BDF8, SuitWeapon.ARC_WHIP_LASH),
        CRIMSON_DYNAMO("CRIMSON DYNAMO — Soviet Mech", BossBar.Color.RED, 290.0, 16.0, 15.0, 0.27, 0xFACC15, SuitWeapon.EMP_PULSE),
        TITANIUM_MAN("TITANIUM MAN — Bullski", BossBar.Color.GREEN, 330.0, 18.0, 16.0, 0.26, 0x4ADE80, SuitWeapon.PLASMA_CANNON),
        MANDARIN("THE MANDARIN — Ten Rings", BossBar.Color.PURPLE, 380.0, 15.0, 18.0, 0.34, 0xC084FC, SuitWeapon.TEN_RINGS_BEAM),
        INFINITE_ULTRON("INFINITE ULTRON — Six Stones", BossBar.Color.YELLOW, 600.0, 26.0, 24.0, 0.36, 0xFACC15, SuitWeapon.BIFROST_BEAM);

        public final String title;
        public final BossBar.Color barColor;
        public final double maxHp, armor, atk, speed;
        public final int glowRgb;
        public final SuitWeapon signatureWeapon;

        VillainKind(String title, BossBar.Color barColor, double maxHp, double armor, double atk, double speed, int glowRgb, SuitWeapon signatureWeapon) {
            this.title = title; this.barColor = barColor; this.maxHp = maxHp; this.armor = armor;
            this.atk = atk; this.speed = speed; this.glowRgb = glowRgb; this.signatureWeapon = signatureWeapon;
        }
    }

    private final VillainKind kind;
    private final ServerBossBar bossBar;
    private int attackCd = 35;
    private int mandarinPhase = 0;

    public MarvelVillainEntity(EntityType<? extends HostileEntity> type, World world, VillainKind kind) {
        super(type, world);
        this.kind = kind;
        this.bossBar = new ServerBossBar(Text.literal(kind.title), kind.barColor, BossBar.Style.NOTCHED_10);
        this.experiencePoints = 200;
    }

    public VillainKind getKind() { return kind; }

    public static DefaultAttributeContainer.Builder createAttributes(VillainKind k) {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, k.maxHp)
            .add(EntityAttributes.ARMOR, k.armor)
            .add(EntityAttributes.ATTACK_DAMAGE, k.atk)
            .add(EntityAttributes.MOVEMENT_SPEED, k.speed)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.7)
            .add(EntityAttributes.FOLLOW_RANGE, 44.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 28.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) return;
        ServerWorld sw = (ServerWorld) this.getEntityWorld();
        bossBar.setPercent(this.getHealth() / this.getMaxHealth());

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            attackCd--;
            double distSq = this.squaredDistanceTo(target);
            if (attackCd <= 0 && distSq < 36.0 * 36.0) {
                Vec3d start = this.getEyePos();
                Vec3d end = target.getEyePos();
                SuitCombatHandler.broadcastVisual(sw, kind.signatureWeapon, start, end, kind.glowRgb, 16);
                switch (kind) {
                    case WHIPLASH -> {
                        ModSounds.playEnergyBlade(sw, start.x, start.y, start.z);
                        target.damage(sw, sw.getDamageSources().mobAttack(this), 12.0f);
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 2));
                    }
                    case CRIMSON_DYNAMO -> {
                        ModSounds.playEmp(sw, start.x, start.y, start.z);
                        target.damage(sw, sw.getDamageSources().magic(), 13.0f);
                    }
                    case TITANIUM_MAN -> {
                        ModSounds.playPlasmaCannon(sw, start.x, start.y, start.z);
                        target.damage(sw, sw.getDamageSources().mobAttack(this), 15.0f);
                    }
                    case MANDARIN -> {
                        // Cycles Ten Rings Elemental Modes (0=Inferno Fire, 1=Cryo Freeze, 2=Vortex Lightning)!
                        int elem = (mandarinPhase++) % 3;
                        int elemCol = elem == 0 ? 0xF97316 : (elem == 1 ? 0x38BDF8 : 0xA855F7);
                        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.TEN_RINGS_BEAM, start, end, elemCol, 16);
                        ModSounds.playUnibeam(sw, start.x, start.y, start.z);
                        target.damage(sw, sw.getDamageSources().magic(), this.getHealth() < this.getMaxHealth() * 0.5f ? 20.0f : 16.0f);
                        if (elem == 0) target.setOnFireFor(5);
                        else if (elem == 1) target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 3));
                        else target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 1));
                    }
                    case INFINITE_ULTRON -> {
                        ModSounds.playOrbitalStrike(sw, end.x, end.y, end.z);
                        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ORBITAL_STRIKE, end.add(0, 48, 0), end, 0xFACC15, 22);
                        target.damage(sw, sw.getDamageSources().magic(), 22.0f);
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 1));
                    }
                }
                attackCd = 44;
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
            switch (kind) {
                case WHIPLASH -> {
                    this.dropStack(sw, new ItemStack(ModItems.WHIPLASH_ARC_WHIP));
                    this.dropStack(sw, new ItemStack(ModItems.WEAPON_MODULES.get(SuitWeapon.ARC_WHIP_LASH)));
                    this.dropStack(sw, new ItemStack(ModItems.PALLADIUM_INGOT, 4));
                }
                case CRIMSON_DYNAMO -> {
                    this.dropStack(sw, new ItemStack(ModItems.MOD_TESLA_MATRIX));
                    this.dropStack(sw, new ItemStack(ModItems.GOLD_TITANIUM_INGOT, 5));
                }
                case TITANIUM_MAN -> {
                    this.dropStack(sw, new ItemStack(ModItems.TITANIUM_X_PLATING, 3));
                    this.dropStack(sw, new ItemStack(ModItems.VIBRANIUM_INGOT, 3));
                }
                case MANDARIN -> {
                    this.dropStack(sw, new ItemStack(ModItems.MANDARIN_TEN_RINGS));
                    this.dropStack(sw, new ItemStack(ModItems.MOD_MAKLUAN_AMPLIFIER));
                    this.dropStack(sw, new ItemStack(ModItems.WEAPON_MODULES.get(SuitWeapon.TEN_RINGS_BEAM)));
                }
                case INFINITE_ULTRON -> {
                    this.dropStack(sw, new ItemStack(ModItems.MOD_INFINITY_CELL));
                    this.dropStack(sw, new ItemStack(ModItems.URU_INGOT, 6));
                    this.dropStack(sw, new ItemStack(ModItems.NANOTECH_CLUSTER, 6));
                    this.dropStack(sw, com.pachecows.ironcraft.suit.SuitHelper.createCapsule(com.pachecows.ironcraft.suit.SuitPreset.INFINITE_ULTRON));
                }
            }
        }
    }
}
