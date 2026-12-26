package com.pachecows.ironcraft.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

/**
 * Shared BlockEntity for our transforming 3D Multiblock Machines
 * (Veronica Orbital Launch Tower, Stark Particle Accelerator, and Stark Armor Station).
 */
public class StarkMachineBlockEntity extends BlockEntity {
    private ItemStack[] loadedSuit = null;
    private String loadedSuitName = "Mark XLIV (Hulkbuster)";

    public StarkMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void setLoadedSuit(ItemStack[] suit, String name) {
        this.loadedSuit = suit;
        this.loadedSuitName = name;
        markDirty();
    }

    public ItemStack[] getLoadedSuit() {
        return loadedSuit;
    }

    public String getLoadedSuitName() {
        return loadedSuitName;
    }
}
