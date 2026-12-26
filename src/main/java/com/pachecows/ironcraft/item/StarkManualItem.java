package com.pachecows.ironcraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Stark Industries Holographic Field Manual Tablet:
 * Right-click to open the interactive 6-tab Stark OS Field Guide GUI!
 */
public class StarkManualItem extends Item {
    public static Runnable openScreenHook = () -> {};

    public StarkManualItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient()) {
            openScreenHook.run();
        }
        return ActionResult.SUCCESS;
    }
}
