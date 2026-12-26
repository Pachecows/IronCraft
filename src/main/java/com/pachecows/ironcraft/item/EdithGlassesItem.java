package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

/**
 * Tony Stark's E.D.I.T.H. Tactical Glasses (Spider-Man: Far From Home):
 * - Right-Click: Calls down a 5-target E.D.I.T.H. Orbital Combat Drone Laser Strike on nearby hostiles!
 * - Shift + Right-Click: Satellite X-Ray Recon — highlights all living threats within 64 blocks!
 */
public class EdithGlassesItem extends Item {
    public EdithGlassesItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) return ActionResult.SUCCESS;

        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            if (user.isSneaking()) {
                // Satellite X-Ray Recon
                List<LivingEntity> entities = sw.getEntitiesByClass(LivingEntity.class,
                    Box.of(user.getEntityPos(), 128, 64, 128), e -> e != user && e.isAlive());
                int hostiles = 0;
                for (LivingEntity e : entities) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 300, 0, true, false, false));
                    if (e instanceof HostileEntity) hostiles++;
                }
                sw.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.PLAYERS, 1.0f, 1.5f);
                ServerPlayNetworking.send(sp, new JarvisVoicePayload("scan_complete"));
                sp.sendMessage(Text.literal("E.D.I.T.H.: Satellite Recon active — " + hostiles + " hostile(s) highlighted within 64m!").formatted(Formatting.AQUA), true);
                user.getItemCooldownManager().set(stack, 60);
            } else {
                // Orbital Combat Drone Laser Strike (up to 5 nearest hostiles within 40m!)
                List<HostileEntity> targets = sw.getEntitiesByClass(HostileEntity.class,
                    Box.of(user.getEntityPos(), 80, 48, 80), LivingEntity::isAlive);
                targets.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(user)));
                int struck = 0;
                for (int i = 0; i < Math.min(5, targets.size()); i++) {
                    HostileEntity t = targets.get(i);
                    Vec3d dronePos = t.getEntityPos().add((i - 2) * 2.5, 18.0, (i % 2 == 0 ? 2.0 : -2.0));
                    Vec3d hitPos = t.getEntityPos().add(0, t.getHeight() * 0.5, 0);
                    SuitCombatHandler.broadcastVisual(sw, SuitWeapon.PHOTON_CANNON, dronePos, hitPos, 0x38BDF8, 14);
                    sw.spawnParticles(ParticleTypes.EXPLOSION, hitPos.x, hitPos.y, hitPos.z, 2, 0.3, 0.3, 0.3, 0.04);
                    t.damage(sw, sw.getDamageSources().playerAttack(user), 24.0f);
                    struck++;
                }
                if (struck > 0) {
                    sw.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.75f, 1.4f);
                    ServerPlayNetworking.send(sp, new JarvisVoicePayload("edith_strike"));
                    sp.sendMessage(Text.literal("E.D.I.T.H.: Combat Drone Strike engaged on " + struck + " target(s)!").formatted(Formatting.AQUA), true);
                    user.getItemCooldownManager().set(stack, 80);
                } else {
                    sp.sendMessage(Text.literal("E.D.I.T.H.: No hostile targets detected within 40m.").formatted(Formatting.YELLOW), true);
                }
            }
        }
        return ActionResult.SUCCESS;
    }
}
