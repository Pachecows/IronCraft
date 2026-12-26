package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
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
 * Handheld Sculpted 3D Nanotech Energy Greatsword:
 * Right-Click unleashes a sweeping 3D plasma crescent slash hitting all hostiles in front of you!
 */
public class StarkNanoSwordItem extends Item {
    public StarkNanoSwordItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient() || !(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        ReactorData reactor = SuitHelper.getReactorData(user);
        int cost = 180;
        if (!user.getAbilities().creativeMode && reactor != null && !reactor.canConsume(cost)) {
            user.sendMessage(Text.literal("Insufficient Arc Energy for Nano Greatsword slash!").formatted(Formatting.RED), true);
            return ActionResult.FAIL;
        }
        if (!user.getAbilities().creativeMode && reactor != null) {
            SuitHelper.setReactorData(user, reactor.consume(cost));
        }

        Vec3d eye = user.getEyePos();
        Vec3d look = user.getRotationVec(1.0f).normalize();
        Vec3d slashCenter = eye.add(look.multiply(3.5));
        int glow = reactor != null ? reactor.getTier().getGlowColor() : 0x38BDF8;
        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.ENERGY_BLADE, eye.add(0, -0.2, 0), slashCenter, glow, 10);
        ModSounds.playEnergyBlade(sw, eye.x, eye.y, eye.z);

        float dmg = reactor != null ? (18.0f * reactor.getWeaponDamageMultiplier()) : 14.0f;
        for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, Box.of(slashCenter, 7.0, 4.5, 7.0), t -> t != user && t.isAlive())) {
            e.damage(sw, sw.getDamageSources().playerAttack(user), dmg);
            e.addVelocity(look.x * 0.85, 0.35, look.z * 0.85);
        }
        user.getItemCooldownManager().set(user.getStackInHand(hand), 10);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("3D Sculpted Nanotech Plasma Greatsword").formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Right-Click: Sweeping 3D plasma crescent slash (scales with Arc Reactor)").formatted(Formatting.GRAY));
    }
}
