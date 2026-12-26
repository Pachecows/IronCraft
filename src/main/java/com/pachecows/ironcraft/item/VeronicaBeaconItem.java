package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitPreset;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Veronica Orbital Hulkbuster Drop Pod Beacon (Avengers: Age of Ultron)!
 */
public class VeronicaBeaconItem extends Item {
    public VeronicaBeaconItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient() && world instanceof ServerWorld sw) {
            deployVeronica(sw, user);
            ItemStack stack = user.getStackInHand(hand);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
        }
        return ActionResult.SUCCESS;
    }

    public static void deployVeronica(ServerWorld world, PlayerEntity player) {
        if (!com.pachecows.ironcraft.suit.VeronicaSatelliteManager.isLaunched()) {
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Veronica Satellite is NOT in orbit! Launch her from a Veronica Launch Pad first.").formatted(Formatting.RED), true);
            return;
        }
        Vec3d target = player.getEntityPos();
        Vec3d sky = com.pachecows.ironcraft.suit.VeronicaSatelliteManager.getSatellitePos(target);

        // Broadcast Veronica Orbital Drop Pod descending FROM Veronica's actual orbital satellite position!
        SuitCombatHandler.broadcastVisual(world, SuitWeapon.ORBITAL_STRIKE, sky, target, 0xF59E0B, 34);
        ModSounds.playOrbitalStrike(world, target.x, target.y, target.z);
        ModSounds.playSuitDeploy(world, target.x, target.y, target.z);

        world.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, target.x, target.y + 0.5, target.z, 22, 1.8, 0.8, 1.8, 0.06);
        world.spawnParticles(ParticleTypes.LAVA, target.x, target.y + 0.6, target.z, 24, 1.5, 0.6, 1.5, 0.25);

        Box shock = Box.of(target, 14.0, 8.0, 14.0);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, shock, ent -> ent != player && ent.isAlive())) {
            Vec3d push = e.getEntityPos().subtract(target).normalize().multiply(2.1);
            e.addVelocity(push.x, 0.75, push.z);
            e.damage(world, world.getDamageSources().explosion(player, player), 14.0f);
        }

        // Equip the player's CUSTOM loaded orbital suit (or Mark XLIV Hulkbuster by default!)
        ItemStack[] dropSuit = com.pachecows.ironcraft.suit.VeronicaSatelliteManager.getDropPodSuitCopy();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            ItemStack old = player.getEquippedStack(slots[i]).copy();
            player.equipStack(slots[i], dropSuit[i]);
            if (!old.isEmpty() && !player.getInventory().insertStack(old)) {
                player.dropItem(old, false);
            }
        }

        player.sendMessage(Text.literal("J.A.R.V.I.S.: Veronica Drop Pod landed — ["
            + com.pachecows.ironcraft.suit.VeronicaSatelliteManager.getLoadedSuitName() + "] Online!").formatted(Formatting.GOLD), true);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Veronica Orbital Satellite Beacon (Age of Ultron)").formatted(Formatting.GOLD));
        textConsumer.accept(Text.literal("Right-click to drop-pod the 1.65x Mark XLIV Hulkbuster!").formatted(Formatting.AQUA));
    }
}
