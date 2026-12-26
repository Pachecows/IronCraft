package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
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
 * Usable custom villain artifacts dropped by Whiplash (Arc Whip) & The Mandarin (Ten Rings)!
 */
public class VillainWeaponItem extends Item {
    private final boolean tenRings;

    public VillainWeaponItem(boolean tenRings, Settings settings) {
        super(settings.maxCount(1).maxDamage(250));
        this.tenRings = tenRings;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient() || !(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        user.getItemCooldownManager().set(user.getStackInHand(hand), tenRings ? 26 : 12);

        Vec3d start = user.getEyePos().add(0, -0.2, 0);
        Vec3d dir = user.getRotationVec(1.0f).normalize();
        double range = tenRings ? 32.0 : 14.0;
        Vec3d end = start.add(dir.multiply(range));

        SuitCombatHandler.broadcastVisual(sw, tenRings ? SuitWeapon.TEN_RINGS_BEAM : SuitWeapon.ARC_WHIP_LASH,
            start.add(dir.multiply(0.5)), end, tenRings ? 0xC084FC : 0x38BDF8, 14);
        if (tenRings) ModSounds.playUnibeam(sw, start.x, start.y, start.z);
        else ModSounds.playEnergyBlade(sw, start.x, start.y, start.z);

        for (double d = 1.5; d <= range; d += 1.0) {
            Vec3d p = start.add(dir.multiply(d));
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, Box.of(p, 1.8, 1.8, 1.8), t -> t != user && t.isAlive())) {
                e.damage(sw, sw.getDamageSources().playerAttack(user), tenRings ? 22.0f : 13.0f);
                if (tenRings) {
                    e.setOnFireFor(5);
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 3));
                } else {
                    // Arc Whip pulls target slightly & shocks!
                    Vec3d pull = start.subtract(e.getEntityPos()).normalize().multiply(0.65);
                    e.addVelocity(pull.x, 0.3, pull.z);
                }
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal(tenRings
            ? "Artifact of The Mandarin — Fires Cosmic Ten Rings Energy!"
            : "Weapon of Ivan Vanko — Electrified Plasma Arc Whip!").formatted(tenRings ? Formatting.LIGHT_PURPLE : Formatting.AQUA));
        textConsumer.accept(Text.literal("Right-click to unleash attack.").formatted(Formatting.GRAY));
    }
}
