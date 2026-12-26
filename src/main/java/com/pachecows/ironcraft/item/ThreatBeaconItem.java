package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.suit.BossRaidManager;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Stark Threat Beacon: Triggers the 3-Wave Avengers-Level Marvel Villain Invasion!
 */
public class ThreatBeaconItem extends Item {
    public ThreatBeaconItem(Settings settings) {
        super(settings.maxCount(16));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient() && user instanceof ServerPlayerEntity sp) {
            BossRaidManager.startRaid(sp);
            if (!user.getAbilities().creativeMode) {
                user.getStackInHand(hand).decrement(1);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("3-Wave Marvel Boss Invasion Event").formatted(Formatting.RED));
        textConsumer.accept(Text.literal("Defeat all 6 Marvel Villains for Legendary Stark Rewards!").formatted(Formatting.GOLD));
    }
}
