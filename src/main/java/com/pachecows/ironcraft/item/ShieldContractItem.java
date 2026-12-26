package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.network.JarvisVoicePayload;
import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * S.H.I.E.L.D. Bounty Mission Contract ("Armor Wars"):
 * Spawns a high-value rogue Marvel Villain bounty target nearby + grants immediate S.H.I.E.L.D. tactical supply drop!
 */
public class ShieldContractItem extends Item {
    public ShieldContractItem(Settings settings) {
        super(settings.maxCount(16));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient() || !(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;

        var types = new net.minecraft.entity.EntityType<?>[]{
            ModEntities.WHIPLASH, ModEntities.CRIMSON_DYNAMO, ModEntities.TITANIUM_MAN, ModEntities.IRON_MONGER
        };
        var pick = types[sw.random.nextInt(types.length)];
        var boss = pick.create(sw, SpawnReason.EVENT);
        if (boss != null) {
            double ang = sw.random.nextDouble() * Math.PI * 2.0;
            double bx = user.getX() + Math.cos(ang) * 18.0;
            double bz = user.getZ() + Math.sin(ang) * 18.0;
            boss.refreshPositionAndAngles(bx, user.getY() + 2.0, bz, 0f, 0f);
            sw.spawnEntity(boss);

            // S.H.I.E.L.D. mission stipend
            ItemStack stipend = new ItemStack(ModItems.NANOTECH_CLUSTER, 2);
            if (!user.getInventory().insertStack(stipend)) user.dropItem(stipend, false);
            if (!user.getAbilities().creativeMode) user.getStackInHand(hand).decrement(1);
            if (user instanceof ServerPlayerEntity sp) {
                ServerPlayNetworking.send(sp, new JarvisVoicePayload("raid_start"));
            }
            user.sendMessage(Text.literal("S.H.I.E.L.D. CONTRACT ACTIVE: Eliminate rogue target at ["
                + Math.round(bx) + ", " + Math.round(bz) + "]! (+2 Nanotech Clusters stipend)").formatted(Formatting.GOLD), false);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("S.H.I.E.L.D. Armor Wars Bounty Contract").formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Right-Click: Deploy rogue villain bounty & receive Nanotech stipend").formatted(Formatting.GRAY));
    }
}
