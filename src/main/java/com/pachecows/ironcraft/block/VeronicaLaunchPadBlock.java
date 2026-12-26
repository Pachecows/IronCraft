package com.pachecows.ironcraft.block;

import com.mojang.serialization.MapCodec;
import com.pachecows.ironcraft.registry.ModBlockEntities;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitWeapon;
import com.pachecows.ironcraft.suit.VeronicaSatelliteManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.EquipmentSlot;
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
 * Veronica Orbital Launch Pad Multiblock!
 * Surround with a 3x3 metallic launch deck (Iron / Quartz / Smooth Stone / Deepslate) -> transforms into a 3D Orbital Rocket Tower!
 * Sneak + Right-click while wearing ANY custom suit to load it into Veronica's drop pod, then Right-click to LAUNCH Veronica into orbit!
 */
public class VeronicaLaunchPadBlock extends BlockWithEntity {
    public static final MapCodec<VeronicaLaunchPadBlock> CODEC = createCodec(VeronicaLaunchPadBlock::new);
    public static final BooleanProperty FORMED = BooleanProperty.of("formed");
    public static final net.minecraft.state.property.EnumProperty<net.minecraft.util.math.Direction> FACING = net.minecraft.state.property.Properties.HORIZONTAL_FACING;

    public VeronicaLaunchPadBlock(Settings settings) {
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
        return new StarkMachineBlockEntity(ModBlockEntities.VERONICA_LAUNCH_PAD, pos, state);
    }

    public static boolean checkMultiblock(World world, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                Block b = world.getBlockState(center.add(dx, 0, dz)).getBlock();
                boolean isCorner = (dx != 0 && dz != 0);
                if (isCorner && b != com.pachecows.ironcraft.registry.ModBlocks.ORBITAL_THRUSTER_VENT) return false;
                if (!isCorner && b != com.pachecows.ironcraft.registry.ModBlocks.LAUNCH_PAD_CASING) return false;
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
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(sp, new com.pachecows.ironcraft.network.MultiblockGhostPayload(pos, 0));
            }
            player.sendMessage(Text.literal("Veronica Pad incomplete! Follow the 3D Hologram: 4x Launch Deck Plating (sides) + 4x Orbital Exhaust Vents (corners).").formatted(Formatting.RED), true);
            return ActionResult.FAIL;
        }

        if (!(world instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        StarkMachineBlockEntity be = world.getBlockEntity(pos) instanceof StarkMachineBlockEntity m ? m : null;

        // Sneak + Right-click while wearing a custom IronCraft suit -> Load THAT custom suit into Veronica's Drop Pod!
        if (player.isSneaking() && !SuitHelper.getChestplate(player).isEmpty() && be != null) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            ItemStack[] suit = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                suit[i] = player.getEquippedStack(slots[i]).copy();
                player.equipStack(slots[i], ItemStack.EMPTY);
            }
            SuitData sd = suit[1].getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
            be.setLoadedSuit(suit, sd.suitName());
            ModSounds.playSuitDeploy(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            player.sendMessage(Text.literal("Loaded custom suit [" + sd.suitName() + "] into Veronica! Right-click pad to LAUNCH into orbit!").formatted(Formatting.AQUA), true);
            return ActionResult.SUCCESS;
        }

        // Launch Veronica Satellite into orbit!
        ItemStack[] customSuit = be != null ? be.getLoadedSuit() : null;
        String suitName = be != null ? be.getLoadedSuitName() : "Mark XLIV (Hulkbuster)";
        VeronicaSatelliteManager.launch(sw.getServer(), pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, customSuit, suitName);

        Vec3d origin = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5);
        // Dramatic 6-second 3D Space-Engineers-style Auto Cargo Rocket Liftoff Animation!
        var rocketPayload = new com.pachecows.ironcraft.network.AttackVisualPayload(
            -2, origin.x, origin.y, origin.z, origin.x, origin.y + 145.0, origin.z, 0xF97316, 120);
        for (var sp : sw.getPlayers()) {
            if (sp.squaredDistanceTo(origin) < 256.0 * 256.0) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(sp, rocketPayload);
            }
        }
        sw.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, origin.x, origin.y, origin.z, 55, 2.0, 1.0, 2.0, 0.14);
        sw.spawnParticles(ParticleTypes.FLAME, origin.x, origin.y, origin.z, 65, 1.6, 0.8, 1.6, 0.28);
        ModSounds.playOrbitalStrike(sw, origin.x, origin.y, origin.z);

        player.sendMessage(Text.literal("J.A.R.V.I.S.: VERONICA SATELLITE LAUNCHED INTO ORBIT! Payload: " + suitName + " | Orbital Strikes & 256m House Party Online!").formatted(Formatting.GOLD), true);
        return ActionResult.SUCCESS;
    }
}
