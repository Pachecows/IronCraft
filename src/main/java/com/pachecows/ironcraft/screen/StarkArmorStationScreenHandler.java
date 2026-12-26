package com.pachecows.ironcraft.screen;

import com.pachecows.ironcraft.network.StationActionPayload;
import com.pachecows.ironcraft.reactor.ArcReactorItem;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.reactor.ReactorMod;
import com.pachecows.ironcraft.reactor.ReactorModItem;
import com.pachecows.ironcraft.reactor.ReactorTier;
import com.pachecows.ironcraft.registry.ModBlocks;
import com.pachecows.ironcraft.registry.ModDataComponents;
import com.pachecows.ironcraft.registry.ModItems;
import com.pachecows.ironcraft.registry.ModScreenHandlers;
import com.pachecows.ironcraft.suit.ModularArmorItem;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitAlloy;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitHelper;
import com.pachecows.ironcraft.suit.SuitPaint;
import com.pachecows.ironcraft.suit.SuitPreset;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class StarkArmorStationScreenHandler extends ScreenHandler {
    public static final int SLOT_HELMET = 0;
    public static final int SLOT_CHEST = 1;
    public static final int SLOT_LEGS = 2;
    public static final int SLOT_BOOTS = 3;
    public static final int SLOT_REACTOR = 4;
    public static final int SLOT_MOD = 5;

    private final Inventory stationInv = new SimpleInventory(6);
    private final ScreenHandlerContext context;
    private final PlayerEntity viewer;

    public StarkArmorStationScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ScreenHandlerContext.EMPTY);
    }

    public StarkArmorStationScreenHandler(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context) {
        super(ModScreenHandlers.STARK_ARMOR_STATION, syncId);
        this.context = context;
        this.viewer = playerInventory.player;

        // Left column: 4 modular armor slots (Helmet, Chest, Legs, Boots)
        this.addSlot(new ArmorFilterSlot(stationInv, SLOT_HELMET, 14, 34, EquipmentType.HELMET));
        this.addSlot(new ArmorFilterSlot(stationInv, SLOT_CHEST, 14, 54, EquipmentType.CHESTPLATE));
        this.addSlot(new ArmorFilterSlot(stationInv, SLOT_LEGS, 14, 74, EquipmentType.LEGGINGS));
        this.addSlot(new ArmorFilterSlot(stationInv, SLOT_BOOTS, 14, 94, EquipmentType.BOOTS));

        // Reactor & Reactor Mod Chip slots
        this.addSlot(new Slot(stationInv, SLOT_REACTOR, 40, 44) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.getItem() instanceof ArcReactorItem;
            }
        });
        this.addSlot(new Slot(stationInv, SLOT_MOD, 40, 74) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.getItem() instanceof ReactorModItem
                    || stack.getItem() instanceof com.pachecows.ironcraft.suit.WeaponModuleItem
                    || stack.getItem() instanceof com.pachecows.ironcraft.suit.TechModuleItem;
            }
        });

        // Player Inventory (3x9) centered in 340px Stark OS terminal
        int invX = 89;
        int invY = 152;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, invX + col * 18, invY + row * 18));
            }
        }
        // Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, invX + col * 18, invY + 58));
        }
    }

    public Inventory getStationInventory() {
        return stationInv;
    }

    public void handleStationAction(PlayerEntity player, int actionType, String payload) {
        switch (actionType) {
            case StationActionPayload.CYCLE_ALLOY -> {
                SuitData data = getPrimarySuitData();
                if (data == null) return;
                SuitAlloy next = data.getAlloy().next();
                applyToAllArmorSlots(data.withAlloy(next));
                playClick(player, 1.3f);
            }
            case StationActionPayload.CYCLE_PAINT -> {
                SuitData data = getPrimarySuitData();
                if (data == null) return;
                SuitPaint next = data.getPaint().next();
                applyToAllArmorSlots(data.withPaint(next));
                playClick(player, 1.5f);
            }
            case StationActionPayload.TOGGLE_WEAPON -> {
                SuitData data = getPrimarySuitData();
                SuitWeapon w = SuitWeapon.byId(payload);
                if (data == null || w == null) return;
                Item moduleItem = ModItems.WEAPON_MODULES.get(w);
                if (!data.hasWeapon(w)) {
                    if (!player.getAbilities().creativeMode) {
                        ReactorData rd = getActiveReactorData();
                        int tier = rd != null ? rd.getTier().getTier() : 0;
                        if (tier < w.getMinReactorTier()) {
                            player.sendMessage(Text.literal("Requires Tier " + w.getMinReactorTier() + " Arc Reactor for " + w.getDisplayName()).formatted(Formatting.RED), true);
                            return;
                        }
                        if (!consumeModuleFromStationOrInv(player, moduleItem)) {
                            player.sendMessage(Text.literal("Craft " + w.getDisplayName() + " Module at the Stark Fabrication Table first!").formatted(Formatting.YELLOW), true);
                            return;
                        }
                    }
                    applyToAllArmorSlots(data.toggleWeapon(w));
                    playAssemble(player);
                } else {
                    applyToAllArmorSlots(data.toggleWeapon(w));
                    if (!player.getAbilities().creativeMode && moduleItem != null) {
                        ItemStack ret = new ItemStack(moduleItem);
                        if (!player.getInventory().insertStack(ret)) player.dropItem(ret, false);
                    }
                    playClick(player, 1.0f);
                }
            }
            case StationActionPayload.TOGGLE_ABILITY -> {
                SuitData data = getPrimarySuitData();
                SuitAbility a = SuitAbility.byId(payload);
                if (data == null || a == null) return;
                Item moduleItem = ModItems.TECH_MODULES.get(a);
                if (!data.hasAbility(a)) {
                    if (!player.getAbilities().creativeMode) {
                        ReactorData rd = getActiveReactorData();
                        int tier = rd != null ? rd.getTier().getTier() : 0;
                        if (tier < a.getMinReactorTier()) {
                            player.sendMessage(Text.literal("Requires Tier " + a.getMinReactorTier() + " Arc Reactor for " + a.getDisplayName()).formatted(Formatting.RED), true);
                            return;
                        }
                        if (!consumeModuleFromStationOrInv(player, moduleItem)) {
                            player.sendMessage(Text.literal("Craft " + a.getDisplayName() + " Module at the Stark Fabrication Table first!").formatted(Formatting.YELLOW), true);
                            return;
                        }
                    }
                    applyToAllArmorSlots(data.toggleAbility(a));
                    playAssemble(player);
                } else {
                    applyToAllArmorSlots(data.toggleAbility(a));
                    if (!player.getAbilities().creativeMode && moduleItem != null) {
                        ItemStack ret = new ItemStack(moduleItem);
                        if (!player.getInventory().insertStack(ret)) player.dropItem(ret, false);
                    }
                    playClick(player, 1.0f);
                }
            }
            case StationActionPayload.APPLY_PRESET -> {
                SuitPreset preset = SuitPreset.byId(payload);
                boolean hasAnyArmor = false;
                for (int i = 0; i < 4; i++) {
                    if (stationInv.getStack(i).getItem() instanceof ModularArmorItem) hasAnyArmor = true;
                }
                if (!hasAnyArmor && player.getAbilities().creativeMode) {
                    ItemStack[] full = SuitHelper.createPresetSuit(preset);
                    for (int i = 0; i < 4; i++) {
                        stationInv.setStack(i, full[i]);
                    }
                    playAssemble(player);
                    return;
                }
                if (!hasAnyArmor) {
                    player.sendMessage(Text.literal("Place Modular Iron Armor piece(s) in the left slots to apply blueprint!").formatted(Formatting.YELLOW), true);
                    return;
                }
                SuitData presetData = SuitData.fromPreset(preset);
                ReactorData presetReactor = player.getAbilities().creativeMode
                    ? ReactorData.createWithMods(preset.getReactorTier(), preset.getReactorMods())
                    : getActiveReactorData();
                for (int i = 0; i < 4; i++) {
                    ItemStack s = stationInv.getStack(i);
                    if (s.getItem() instanceof ModularArmorItem) {
                        SuitHelper.applySuitData(s, presetData, i == SLOT_CHEST ? presetReactor : null);
                    }
                }
                playAssemble(player);
            }
            case StationActionPayload.INSTALL_REACTOR_MOD -> {
                ItemStack modStack = stationInv.getStack(SLOT_MOD);
                if (!(modStack.getItem() instanceof ReactorModItem modItem)) {
                    player.sendMessage(Text.literal("Place a Reactor Mod Chip in the Mod slot!").formatted(Formatting.YELLOW), true);
                    return;
                }
                ReactorMod mod = modItem.getMod();
                ItemStack reactorStack = stationInv.getStack(SLOT_REACTOR);
                ItemStack chestStack = stationInv.getStack(SLOT_CHEST);

                if (!reactorStack.isEmpty() && reactorStack.getItem() instanceof ArcReactorItem ri) {
                    ReactorData current = ArcReactorItem.getReactorData(reactorStack, ri.getTier());
                    if (current.hasMod(mod) || current.modIds().size() >= ReactorData.MAX_MODS) {
                        player.sendMessage(Text.literal("Cannot install mod (already installed or max " + ReactorData.MAX_MODS + " mods)!").formatted(Formatting.RED), true);
                        return;
                    }
                    ReactorData updated = current.withAddedMod(mod);
                    int bonus = (updated.getMaxEnergy() - current.getMaxEnergy()) / 4;
                    reactorStack.set(ModDataComponents.REACTOR_DATA, updated.addEnergy(bonus, false));
                } else if (com.pachecows.ironcraft.reactor.PlayerReactorManager.hasPersonalReactor(player)) {
                    ReactorData current = com.pachecows.ironcraft.reactor.PlayerReactorManager.get(player);
                    if (current.hasMod(mod) || current.modIds().size() >= ReactorData.MAX_MODS) {
                        player.sendMessage(Text.literal("Cannot install mod (already installed or max " + ReactorData.MAX_MODS + " mods)!").formatted(Formatting.RED), true);
                        return;
                    }
                    ReactorData updated = current.withAddedMod(mod);
                    int bonus = (updated.getMaxEnergy() - current.getMaxEnergy()) / 4;
                    com.pachecows.ironcraft.reactor.PlayerReactorManager.set(player, updated.addEnergy(bonus, false), true);
                } else if (!chestStack.isEmpty() && chestStack.get(ModDataComponents.REACTOR_DATA) != null) {
                    ReactorData current = chestStack.get(ModDataComponents.REACTOR_DATA);
                    if (current.hasMod(mod) || current.modIds().size() >= ReactorData.MAX_MODS) {
                        player.sendMessage(Text.literal("Cannot install mod (already installed or max " + ReactorData.MAX_MODS + " mods)!").formatted(Formatting.RED), true);
                        return;
                    }
                    ReactorData updated = current.withAddedMod(mod);
                    int bonus = (updated.getMaxEnergy() - current.getMaxEnergy()) / 4;
                    chestStack.set(ModDataComponents.REACTOR_DATA, updated.addEnergy(bonus, false));
                } else {
                    player.sendMessage(Text.literal("Place an Arc Reactor in the Core slot or implant one first!").formatted(Formatting.RED), true);
                    return;
                }
                if (!player.getAbilities().creativeMode) {
                    modStack.decrement(1);
                }
                playAssemble(player);
            }
            case StationActionPayload.INSTALL_REACTOR_TO_SUIT -> {
                ItemStack reactorStack = stationInv.getStack(SLOT_REACTOR);
                if (!(reactorStack.getItem() instanceof ArcReactorItem reactorItem)) {
                    player.sendMessage(Text.literal("Place an Arc Reactor in the Core slot to implant into yourself!").formatted(Formatting.YELLOW), true);
                    return;
                }
                ReactorData newReactor = ArcReactorItem.getReactorData(reactorStack, reactorItem.getTier());
                ReactorData oldReactor = com.pachecows.ironcraft.reactor.PlayerReactorManager.get(player);
                com.pachecows.ironcraft.reactor.PlayerReactorManager.set(player, newReactor, true);

                if (oldReactor != null) {
                    ItemStack oldStack = new ItemStack(getItemForTier(oldReactor.getTier()));
                    oldStack.set(ModDataComponents.REACTOR_DATA, oldReactor);
                    stationInv.setStack(SLOT_REACTOR, oldStack);
                } else {
                    stationInv.setStack(SLOT_REACTOR, ItemStack.EMPTY);
                }
                player.sendMessage(Text.literal("J.A.R.V.I.S.: Personal " + newReactor.getTier().getDisplayName() + " implanted!").formatted(Formatting.AQUA), true);
                playAssemble(player);
            }
            case StationActionPayload.EXTRACT_REACTOR_FROM_SUIT -> {
                if (!stationInv.getStack(SLOT_REACTOR).isEmpty()) return;
                ReactorData personal = com.pachecows.ironcraft.reactor.PlayerReactorManager.get(player);
                if (personal != null) {
                    ItemStack extracted = new ItemStack(getItemForTier(personal.getTier()));
                    extracted.set(ModDataComponents.REACTOR_DATA, personal);
                    com.pachecows.ironcraft.reactor.PlayerReactorManager.set(player, null, true);
                    stationInv.setStack(SLOT_REACTOR, extracted);
                    playClick(player, 0.9f);
                    return;
                }
                ItemStack chestStack = stationInv.getStack(SLOT_CHEST);
                if (!(chestStack.getItem() instanceof ModularArmorItem)) return;
                ReactorData oldReactor = chestStack.get(ModDataComponents.REACTOR_DATA);
                if (oldReactor == null) return;
                ItemStack extracted = new ItemStack(getItemForTier(oldReactor.getTier()));
                extracted.set(ModDataComponents.REACTOR_DATA, oldReactor);
                chestStack.remove(ModDataComponents.REACTOR_DATA);
                stationInv.setStack(SLOT_REACTOR, extracted);
                playClick(player, 0.9f);
            }
            case StationActionPayload.CYCLE_SCALE -> {
                SuitData data = getPrimarySuitData();
                if (data == null) return;
                applyToAllArmorSlots(data.withScale(data.getScale().next()));
                playClick(player, 1.15f);
            }
            case StationActionPayload.TOGGLE_BLOCK_DESTRUCTION -> {
                SuitData data = getPrimarySuitData();
                if (data == null) return;
                applyToAllArmorSlots(data.withBlockDestruction(!data.blockDestruction()));
                playClick(player, 1.6f);
            }
            case StationActionPayload.SET_CUSTOM_COLOR -> {
                SuitData data = getPrimarySuitData();
                if (data == null) return;
                String[] parts = payload.split(":");
                if (parts.length == 2) {
                    try {
                        int ch = Integer.parseInt(parts[0]);
                        int rgb = Integer.parseInt(parts[1], 16);
                        applyToAllArmorSlots(data.withCustomColor(ch, rgb));
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        sendContentUpdates();
    }

    private boolean consumeModuleFromStationOrInv(PlayerEntity player, Item moduleItem) {
        if (moduleItem == null) return false;
        ItemStack modSlot = stationInv.getStack(SLOT_MOD);
        if (modSlot.isOf(moduleItem)) {
            modSlot.decrement(1);
            return true;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(moduleItem)) {
                s.decrement(1);
                return true;
            }
        }
        return false;
    }

    private Item getItemForTier(ReactorTier tier) {
        return switch (tier) {
            case MARK_I -> ModItems.ARC_REACTOR_MARK_I;
            case MARK_II -> ModItems.ARC_REACTOR_MARK_II;
            case VIBRANIUM -> ModItems.ARC_REACTOR_VIBRANIUM;
            case NANOTECH -> ModItems.ARC_REACTOR_NANOTECH;
            case QUANTUM -> ModItems.ARC_REACTOR_QUANTUM;
        };
    }

    public SuitData getPrimarySuitData() {
        for (int i : new int[]{SLOT_CHEST, SLOT_HELMET, SLOT_LEGS, SLOT_BOOTS}) {
            ItemStack s = stationInv.getStack(i);
            if (s.getItem() instanceof ModularArmorItem) {
                return s.getOrDefault(ModDataComponents.SUIT_DATA, SuitData.DEFAULT);
            }
        }
        return null;
    }

    public ReactorData getActiveReactorData() {
        ItemStack r = stationInv.getStack(SLOT_REACTOR);
        if (r.getItem() instanceof ArcReactorItem item) {
            return ArcReactorItem.getReactorData(r, item.getTier());
        }
        ReactorData personal = com.pachecows.ironcraft.reactor.PlayerReactorManager.get(viewer);
        if (personal != null) return personal;
        ItemStack c = stationInv.getStack(SLOT_CHEST);
        if (c.getItem() instanceof ModularArmorItem) {
            return c.get(ModDataComponents.REACTOR_DATA);
        }
        return null;
    }

    private void applyToAllArmorSlots(SuitData suitData) {
        for (int i = 0; i < 4; i++) {
            ItemStack s = stationInv.getStack(i);
            if (s.getItem() instanceof ModularArmorItem) {
                ReactorData existing = i == SLOT_CHEST ? s.get(ModDataComponents.REACTOR_DATA) : null;
                SuitHelper.applySuitData(s, suitData, existing);
            }
        }
    }

    private void playClick(PlayerEntity player, float pitch) {
        player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.6f, pitch);
    }

    private void playAssemble(PlayerEntity player) {
        player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.3f);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            newStack = original.copy();
            if (slotIndex < 6) {
                if (!this.insertItem(original, 6, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.insertItem(original, 0, 6, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (original.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return newStack;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return canUse(this.context, player, ModBlocks.STARK_ARMOR_STATION);
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.context.run((world, pos) -> this.dropInventory(player, this.stationInv));
    }

    private static class ArmorFilterSlot extends Slot {
        private final EquipmentType type;

        public ArmorFilterSlot(Inventory inventory, int index, int x, int y, EquipmentType type) {
            super(inventory, index, x, y);
            this.type = type;
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return stack.getItem() instanceof ModularArmorItem armor && armor.getEquipmentType() == type;
        }
    }
}
