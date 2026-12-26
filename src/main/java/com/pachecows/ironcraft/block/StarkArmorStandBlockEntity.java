package com.pachecows.ironcraft.block;

import com.pachecows.ironcraft.registry.ModBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

public class StarkArmorStandBlockEntity extends BlockEntity {
    // 0=HEAD, 1=CHEST, 2=LEGS, 3=FEET
    private final DefaultedList<ItemStack> armor = DefaultedList.ofSize(4, ItemStack.EMPTY);

    public StarkArmorStandBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STARK_ARMOR_STAND, pos, state);
    }

    public DefaultedList<ItemStack> getArmor() {
        return armor;
    }

    public ItemStack getPiece(int index) {
        return armor.get(index);
    }

    public void setPiece(int index, ItemStack stack) {
        armor.set(index, stack);
        markDirty();
        if (world != null && !world.isClient()) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
        }
    }

    public boolean isEmpty() {
        for (ItemStack s : armor) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    public boolean hasAnyArmor() {
        return !isEmpty();
    }

    public static int slotToIndex(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 0;
            case CHEST -> 1;
            case LEGS -> 2;
            case FEET -> 3;
            default -> -1;
        };
    }

    public static EquipmentSlot indexToSlot(int idx) {
        return switch (idx) {
            case 0 -> EquipmentSlot.HEAD;
            case 1 -> EquipmentSlot.CHEST;
            case 2 -> EquipmentSlot.LEGS;
            default -> EquipmentSlot.FEET;
        };
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        Inventories.writeData(view, armor);
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        armor.clear();
        Inventories.readData(view, armor);
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return createNbt(registries);
    }
}
