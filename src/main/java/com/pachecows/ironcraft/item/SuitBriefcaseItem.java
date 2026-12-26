package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EquipmentSlot;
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
import net.minecraft.world.World;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Mark V Portable Briefcase (Iron Man 2 Monaco Scene):
 * - Shift + Right-click while wearing ANY custom suit: packs all 4 pieces into the briefcase!
 * - Right-click when unarmored: unfolds and equips your stored custom suit with a 3D cyan assembly burst!
 */
public class SuitBriefcaseItem extends Item {
    private static final Map<UUID, ItemStack[]> PACKED_SUITS = new ConcurrentHashMap<>();

    public SuitBriefcaseItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient()) return ActionResult.SUCCESS;
        ServerWorld sw = (ServerWorld) world;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        if (user.isSneaking()) {
            SuitData worn = SuitHelper.getSuitData(user);
            if (worn == null) {
                user.sendMessage(Text.literal("Wear a Modular Iron Man Suit and Shift+Right-Click to pack it into the Mark V Briefcase!").formatted(Formatting.YELLOW), true);
                return ActionResult.SUCCESS;
            }
            ItemStack[] pieces = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                ItemStack s = user.getEquippedStack(slots[i]);
                if (s.getItem() instanceof ModularArmorItem) {
                    pieces[i] = s.copy();
                    user.equipStack(slots[i], ItemStack.EMPTY);
                } else {
                    pieces[i] = ItemStack.EMPTY;
                }
            }
            PACKED_SUITS.put(user.getUuid(), pieces);
            ModSounds.playSuitDeploy(sw, user.getX(), user.getY(), user.getZ());
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.EMP_PULSE, user.getEntityPos().add(0, 1, 0), user.getEntityPos().add(0, 1.4, 0), worn.getGlowColor(), 10);
            user.sendMessage(Text.literal("Packed " + worn.suitName() + " into your Mark V Briefcase!").formatted(Formatting.AQUA), true);
            return ActionResult.SUCCESS;
        }

        ItemStack[] packed = PACKED_SUITS.remove(user.getUuid());
        if (packed == null) {
            user.sendMessage(Text.literal("Mark V Briefcase is empty! Shift+Right-Click while wearing any custom suit to pack it.").formatted(Formatting.YELLOW), true);
            return ActionResult.SUCCESS;
        }
        for (int i = 0; i < 4; i++) {
            if (packed[i] != null && !packed[i].isEmpty()) {
                ItemStack prev = user.getEquippedStack(slots[i]).copy();
                user.equipStack(slots[i], packed[i]);
                if (!prev.isEmpty() && !user.getInventory().insertStack(prev)) {
                    user.dropItem(prev, false);
                }
            }
        }
        ModSounds.playSuitDeploy(sw, user.getX(), user.getY(), user.getZ());
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.0, user.getZ(), 35, 0.5, 0.8, 0.5, 0.16);
        SuitCombatHandler.broadcastVisual(sw, SuitWeapon.EMP_PULSE, user.getEntityPos().add(0, 1, 0), user.getEntityPos().add(0, 1.8, 0), 0x38BDF8, 12);
        user.sendMessage(Text.literal("Mark V Briefcase unfolded! Custom suit equipped!").formatted(Formatting.AQUA), true);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Iron Man 2 Portable Pocket Suit").formatted(Formatting.GOLD));
        textConsumer.accept(Text.literal("Shift + Right-Click: Pack worn custom suit").formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Right-Click: Unfold & equip suit anywhere").formatted(Formatting.GREEN));
    }
}
