package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.registry.ModEntities;
import com.pachecows.ironcraft.registry.ModSounds;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class BossSummonItem extends Item {
    private final String bossName;
    private final Supplier<EntityType<? extends HostileEntity>> entitySupplier;

    public BossSummonItem(String bossName, Supplier<EntityType<? extends HostileEntity>> entitySupplier, Settings settings) {
        super(settings.maxCount(16));
        this.bossName = bossName;
        this.entitySupplier = entitySupplier;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (!(context.getWorld() instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        BlockPos pos = context.getBlockPos().offset(context.getSide());
        PlayerEntity player = context.getPlayer();

        var entity = entitySupplier.get().create(sw, SpawnReason.SPAWN_ITEM_USE);
        if (entity != null) {
            entity.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0f, 0f);
            sw.spawnEntity(entity);
            sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
            ModSounds.playOrbitalStrike(sw, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            if (player != null) {
                player.sendMessage(Text.literal("WARNING: " + bossName + " has arrived!").formatted(Formatting.RED), true);
                if (!player.getAbilities().creativeMode) context.getStack().decrement(1);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Summons Boss: " + bossName).formatted(Formatting.RED));
        textConsumer.accept(Text.literal("Drops exclusive custom villain tech & armor mods!").formatted(Formatting.GOLD));
    }
}
