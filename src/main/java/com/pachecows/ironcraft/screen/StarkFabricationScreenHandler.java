package com.pachecows.ironcraft.screen;

import com.pachecows.ironcraft.block.StarkFabricationRecipes;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModScreenHandlers;
import com.pachecows.ironcraft.registry.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class StarkFabricationScreenHandler extends ScreenHandler {
    private final ScreenHandlerContext context;

    public StarkFabricationScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ScreenHandlerContext.EMPTY);
    }

    public StarkFabricationScreenHandler(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context) {
        super(ModScreenHandlers.STARK_FABRICATION_TABLE, syncId);
        this.context = context;
    }

    public void handleFabricate(PlayerEntity player, String recipeId) {
        StarkFabricationRecipes.Recipe recipe = StarkFabricationRecipes.byId(recipeId);
        if (recipe == null) return;
        if (StarkFabricationRecipes.consumeAndCraft(player, recipe)) {
            ModSounds.playSuitDeploy(player.getEntityWorld(), player.getX(), player.getY(), player.getZ());
            player.sendMessage(Text.literal("Fabricated " + recipe.name() + "!").formatted(Formatting.AQUA), true);
        } else {
            player.sendMessage(Text.literal("Missing required materials for " + recipe.name() + "!").formatted(Formatting.RED), true);
        }
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return canUse(this.context, player, ModBlocks.STARK_FABRICATION_TABLE);
    }
}
