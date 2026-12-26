package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DUM-E — Tony Stark's beloved hydraulic workshop robot arm!
 * - If the player is on fire: instantly sprays Fire Extinguisher foam & grants Fire Resistance!
 * - Otherwise: cheerfully hands you a free Chlorophyll Elixir, Stark Circuit, or workshop snack!
 */
public class StarkDumeBotBlock extends DirectionalStarkBlock {
    private static final Map<UUID, Long> GIFT_COOLDOWNS = new ConcurrentHashMap<>();
    private static final String[] QUIPS = {
        "DUM-E happily hands you a workshop gift! (Please don't donate him to a community college.)",
        "DUM-E beeps proudly and offers you a fresh item from the Stark Malibu Garage!",
        "DUM-E nearly knocked over a Mark II helmet, but saved this for you!",
        "DUM-E whirrs cheerfully — 'Good bot!'",
        "DUM-E mixed this himself. J.A.R.V.I.S. advises checking it twice."
    };

    public StarkDumeBotBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;

        if (world instanceof ServerWorld sw) {
            if (player.isOnFire()) {
                player.extinguish();
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 300, 0, true, false, true));
                sw.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0, player.getZ(), 28, 0.5, 0.7, 0.5, 0.12);
                sw.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.0f, 1.2f);
                player.sendMessage(Text.literal("DUM-E: *PSSSSSHHH!* Fire extinguished, boss!").formatted(Formatting.AQUA), true);
                return ActionResult.SUCCESS;
            }

            long now = sw.getTime();
            long next = GIFT_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
            if (now < next && !player.getAbilities().creativeMode) {
                long secs = (next - now) / 20L;
                sw.playSound(null, pos, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.BLOCKS, 0.6f, 1.5f);
                player.sendMessage(Text.literal("DUM-E: *Happy servo beep!* (Next workshop gift in " + secs + "s)").formatted(Formatting.YELLOW), true);
                return ActionResult.SUCCESS;
            }

            GIFT_COOLDOWNS.put(player.getUuid(), now + 2400L); // 2 minutes
            Random rng = new Random(now ^ player.getUuid().getLeastSignificantBits());
            ItemStack gift = switch (rng.nextInt(4)) {
                case 0 -> new ItemStack(ModItems.CHLOROPHYLL_ELIXIR, 1);
                case 1 -> new ItemStack(ModItems.STARK_CIRCUIT, 1);
                case 2 -> new ItemStack(Items.REDSTONE, 4);
                default -> new ItemStack(Items.GOLDEN_APPLE, 1);
            };
            if (!player.getInventory().insertStack(gift)) player.dropItem(gift, false);
            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.05);
            sw.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 0.8f, 1.35f);
            player.sendMessage(Text.literal(QUIPS[rng.nextInt(QUIPS.length)]).formatted(Formatting.GOLD), true);
        }
        return ActionResult.SUCCESS;
    }
}
