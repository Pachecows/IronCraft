package com.pachecows.ironcraft.block;

import com.mojang.serialization.MapCodec;
import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Stark Particle Accelerator Multiblock (Iron Man 2):
 * Surround with a 3x3 ring of Copper/Iron/Quartz blocks -> converts into a 3D Rotating Particle Accelerator Machine!
 */
public class ParticleAcceleratorBlock extends BlockWithEntity {
    public static final MapCodec<ParticleAcceleratorBlock> CODEC = createCodec(ParticleAcceleratorBlock::new);
    public static final BooleanProperty FORMED = BooleanProperty.of("formed");
    public static final net.minecraft.state.property.EnumProperty<net.minecraft.util.math.Direction> FACING = net.minecraft.state.property.Properties.HORIZONTAL_FACING;

    public ParticleAcceleratorBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FORMED, false).with(FACING, net.minecraft.util.math.Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FORMED, FACING);
    }

    @Override
    public BlockState getPlacementState(net.minecraft.item.ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StarkMachineBlockEntity(ModBlockEntities.PARTICLE_ACCELERATOR, pos, state);
    }

    public static boolean checkMultiblock(World world, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                Block b = world.getBlockState(center.add(dx, 0, dz)).getBlock();
                boolean isCorner = (dx != 0 && dz != 0);
                if (isCorner && b != com.pachecows.ironcraft.registry.ModBlocks.PRISM_EMITTER_PILLAR) return false;
                if (!isCorner && b != com.pachecows.ironcraft.registry.ModBlocks.ACCELERATOR_COIL) return false;
            }
        }
        return true;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;

        boolean valid = checkMultiblock(world, pos);
        if (state.get(FORMED) != valid) {
            world.setBlockState(pos, state.with(FORMED, valid), 3);
        }
        if (!valid) {
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity sp) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(sp, new com.pachecows.ironcraft.network.MultiblockGhostPayload(pos, 1));
            }
            player.sendMessage(Text.literal("Accelerator incomplete! Follow the 3D Hologram: 4x Accelerator Coils (sides) + 4x Prism Emitter Nodes (corners).").formatted(Formatting.RED), true);
            return ActionResult.FAIL;
        }

        ItemStack held = player.getStackInHand(Hand.MAIN_HAND);
        if (!held.isOf(ModItems.ARC_REACTOR_MARK_II)) {
            player.sendMessage(Text.literal("Particle Accelerator ONLINE! Hold a Mark II Core (+4 Vibranium Ingots) to synthesize the New Element!").formatted(Formatting.AQUA), true);
            return ActionResult.SUCCESS;
        }

        boolean creative = player.getAbilities().creativeMode;
        if (!creative && StarkFabricationRecipes.countItem(player, ModItems.VIBRANIUM_INGOT) < 4) {
            player.sendMessage(Text.literal("Need 4 Vibranium Ingots in inventory to synthesize the New Element!").formatted(Formatting.RED), true);
            return ActionResult.FAIL;
        }

        if (!creative) {
            held.decrement(1);
            int rem = 4;
            var inv = player.getInventory();
            for (int i = 0; i < inv.size() && rem > 0; i++) {
                ItemStack s = inv.getStack(i);
                if (s.isOf(ModItems.VIBRANIUM_INGOT)) {
                    int take = Math.min(rem, s.getCount());
                    s.decrement(take);
                    rem -= take;
                }
            }
        }

        ItemStack newElement = new ItemStack(ModItems.ARC_REACTOR_VIBRANIUM);
        if (!player.getInventory().insertStack(newElement)) player.dropItem(newElement, false);

        Vec3d origin = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5);
        if (world instanceof ServerWorld sw) {
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.UNIBEAM, origin, origin.add(0, 16, 0), 0x00F5D4, 28);
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y + 0.5, origin.z, 55, 0.7, 1.2, 0.7, 0.25);
        }
        ModSounds.playUnibeam(world, origin.x, origin.y, origin.z);
        player.sendMessage(Text.literal("J.A.R.V.I.S.: New Element synthesized! Mark VI Vibranium Core online (0% toxicity).").formatted(Formatting.AQUA), true);
        return ActionResult.SUCCESS;
    }
}
