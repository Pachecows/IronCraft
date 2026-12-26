package com.pachecows.ironcraft.item;

import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModSounds;
import com.pachecows.ironcraft.suit.SuitCombatHandler;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.function.Consumer;

/**
 * Stark Instant Workshop Deployer Pod:
 * Right-click any solid block to auto-construct a complete 9x9 Stark Industries Workshop!
 */
public class WorkshopDeployerItem extends Item {
    public WorkshopDeployerItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        var world = context.getWorld();
        if (world.isClient()) return ActionResult.SUCCESS;
        PlayerEntity player = context.getPlayer();
        BlockPos origin = context.getBlockPos().up();

        BlockState wall = ModBlocks.STARK_WALL_PANEL.getDefaultState();
        BlockState floor = ModBlocks.STARK_FLOOR_TILE.getDefaultState();
        BlockState glass = ModBlocks.STARK_REINFORCED_GLASS.getDefaultState();
        BlockState light = ModBlocks.STARK_LIGHT_PANEL.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        int half = 4, height = 5;
        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                for (int dy = 0; dy <= height; dy++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    boolean edgeX = Math.abs(dx) == half;
                    boolean edgeZ = Math.abs(dz) == half;
                    if (dy == 0) {
                        world.setBlockState(p, (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? floor : floor, 2);
                    } else if (dy == height) {
                        world.setBlockState(p, (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? light : wall, 2);
                    } else if (edgeX || edgeZ) {
                        if (dz == -half && Math.abs(dx) <= 1 && dy <= 3) {
                            world.setBlockState(p, air, 2);
                        } else if (dy == 2 && !(edgeX && edgeZ)) {
                            world.setBlockState(p, glass, 2);
                        } else {
                            world.setBlockState(p, wall, 2);
                        }
                    } else {
                        world.setBlockState(p, air, 2);
                    }
                }
            }
        }

        // Formed 3x3 Hall of Armor Gantry Pad in the center floor!
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos gp = origin.add(dx, 0, dz);
                if (dx == 0 && dz == 0) {
                    world.setBlockState(gp, ModBlocks.STARK_GANTRY_CONTROLLER.getDefaultState(), 2);
                } else if (dx != 0 && dz != 0) {
                    world.setBlockState(gp, ModBlocks.GANTRY_SERVO_PYLON.getDefaultState(), 2);
                } else {
                    world.setBlockState(gp, ModBlocks.STARK_TITANIUM_CASING.getDefaultState(), 2);
                }
            }
        }

        // Place full Stark Workshop Equipment: 4 Armor Stands, Station, Fabrication Table, Holo-Table, Supercharger!
        world.setBlockState(origin.add(-3, 1, 3), ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
        world.setBlockState(origin.add(-1, 1, 3), ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
        world.setBlockState(origin.add(1, 1, 3), ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);
        world.setBlockState(origin.add(3, 1, 3), ModBlocks.STARK_ARMOR_STAND.getDefaultState(), 2);

        world.setBlockState(origin.add(-3, 1, 0), ModBlocks.STARK_ARMOR_STATION.getDefaultState(), 2);
        world.setBlockState(origin.add(-3, 1, -1), ModBlocks.STARK_FABRICATION_TABLE.getDefaultState(), 2);
        world.setBlockState(origin.add(3, 1, 0), ModBlocks.STARK_HOLO_TABLE.getDefaultState(), 2);
        world.setBlockState(origin.add(3, 1, -1), ModBlocks.STARK_SUPERCHARGER.getDefaultState(), 2);

        if (world instanceof ServerWorld sw) {
            Vec3d c = Vec3d.ofCenter(origin).add(0, 1.5, 0);
            SuitCombatHandler.broadcastVisual(sw, SuitWeapon.EMP_PULSE, c, c.add(0, 2, 0), 0x38BDF8, 22);
            ModSounds.playSuitDeploy(sw, c.x, c.y, c.z);
        }

        if (player != null) {
            if (!player.getAbilities().creativeMode) context.getStack().decrement(1);
            player.sendMessage(Text.literal("J.A.R.V.I.S.: Stark Industries Workshop deployed!").formatted(Formatting.AQUA), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.literal("Instant 9x9 Stark Industries Lab Deployer").formatted(Formatting.AQUA));
        textConsumer.accept(Text.literal("Includes Armor Station, Fabrication Table, Holo-Table, Supercharger, 4 Stands & Gantry!").formatted(Formatting.GRAY));
    }
}
