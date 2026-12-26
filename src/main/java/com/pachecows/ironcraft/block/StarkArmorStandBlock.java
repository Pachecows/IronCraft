package com.pachecows.ironcraft.block;

import com.mojang.serialization.MapCodec;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.GantryAnimationManager;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitCapsuleItem;
import com.pachecows.ironcraft.suit.SuitHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StarkArmorStandBlock extends BlockWithEntity {
    public static final MapCodec<StarkArmorStandBlock> CODEC = createCodec(StarkArmorStandBlock::new);
    public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;

    public StarkArmorStandBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StarkArmorStandBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;
        if (!(world.getBlockEntity(pos) instanceof StarkArmorStandBlockEntity stand)) return ActionResult.PASS;

        ItemStack held = player.getStackInHand(Hand.MAIN_HAND);

        // 1. Holding a Suit Capsule -> Display the full pre-made suit on this stand!
        if (held.getItem() instanceof SuitCapsuleItem) {
            if (stand.hasAnyArmor()) {
                player.sendMessage(Text.literal("Stand already holds armor! Empty it first.").formatted(Formatting.YELLOW), true);
                return ActionResult.FAIL;
            }
            ItemStack[] pieces = SuitHelper.createPresetSuit(SuitCapsuleItem.getPreset(held));
            for (int i = 0; i < 4; i++) stand.setPiece(i, pieces[i]);
            if (!player.getAbilities().creativeMode) held.decrement(1);
            ModSounds.playSuitDeploy(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            player.sendMessage(Text.literal("Mounted suit onto Stark Armor Stand!").formatted(Formatting.AQUA), true);
            return ActionResult.SUCCESS;
        }

        // 2. Holding a Modular Armor piece -> Mount or swap that slot
        if (held.getItem() instanceof ModularArmorItem armorItem) {
            int idx = StarkArmorStandBlockEntity.slotToIndex(armorItem.getSlot());
            if (idx >= 0) {
                ItemStack prev = stand.getPiece(idx).copy();
                stand.setPiece(idx, held.copyWithCount(1));
                held.decrement(1);
                if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) {
                    player.dropItem(prev, false);
                }
                ModSounds.playSuitDeploy(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
                return ActionResult.SUCCESS;
            }
        }

        // 3. Empty hand -> Trigger Avengers 1 Gantry Equip / Unequip animation with this stand!
        if (player instanceof ServerPlayerEntity sp) {
            boolean wearing = !SuitHelper.getChestplate(sp).isEmpty();
            if (wearing && stand.isEmpty()) {
                GantryAnimationManager.startSequence(sp, pos, false);
                return ActionResult.SUCCESS;
            } else if (!wearing && stand.hasAnyArmor()) {
                GantryAnimationManager.startSequence(sp, pos, true);
                return ActionResult.SUCCESS;
            } else if (wearing) {
                player.sendMessage(Text.literal("This Armor Stand is occupied! Use an empty stand or the Gantry Pad.").formatted(Formatting.YELLOW), true);
            } else {
                player.sendMessage(Text.literal("Stark Armor Stand is empty. Right-click with IronCraft armor or a Suit Capsule!").formatted(Formatting.GRAY), true);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient() && world.getBlockEntity(pos) instanceof StarkArmorStandBlockEntity stand) {
            ItemScatterer.spawn(world, pos, stand.getArmor());
        }
        return super.onBreak(world, pos, state, player);
    }
}
