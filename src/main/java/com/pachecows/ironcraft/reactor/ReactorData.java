package com.pachecows.ironcraft.reactor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.ArrayList;
import java.util.List;

public record ReactorData(String tierId, int energy, List<String> modIds) {
    public static final int MAX_MODS = 6;

    public static final Codec<ReactorData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("tier").forGetter(ReactorData::tierId),
        Codec.INT.fieldOf("energy").forGetter(ReactorData::energy),
        Codec.STRING.listOf().fieldOf("mods").forGetter(ReactorData::modIds)
    ).apply(instance, ReactorData::new));

    public static final PacketCodec<ByteBuf, ReactorData> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.STRING, ReactorData::tierId,
        PacketCodecs.VAR_INT, ReactorData::energy,
        PacketCodecs.STRING.collect(PacketCodecs.toList()), ReactorData::modIds,
        ReactorData::new
    );

    public static ReactorData createDefault(ReactorTier tier) {
        return new ReactorData(tier.getId(), tier.getBaseCapacity(), List.of());
    }

    public static ReactorData createWithMods(ReactorTier tier, List<ReactorMod> mods) {
        List<String> ids = mods.stream().map(ReactorMod::getId).toList();
        ReactorData temp = new ReactorData(tier.getId(), 0, ids);
        return temp.withEnergy(temp.getMaxEnergy());
    }

    public ReactorTier getTier() {
        return ReactorTier.byId(tierId);
    }

    public List<ReactorMod> getMods() {
        List<ReactorMod> result = new ArrayList<>();
        for (String id : modIds) {
            ReactorMod m = ReactorMod.byId(id);
            if (m != null) result.add(m);
        }
        return result;
    }

    public boolean hasMod(ReactorMod mod) {
        return modIds.contains(mod.getId());
    }

    public int getMaxEnergy() {
        float bonus = 0.0f;
        for (ReactorMod m : getMods()) {
            bonus += m.getCapacityBonus();
        }
        return Math.round(getTier().getBaseCapacity() * (1.0f + bonus));
    }

    public int getRechargePerSec(boolean inSunlight) {
        float bonus = 0.0f;
        for (ReactorMod m : getMods()) {
            bonus += m.getRechargeBonus();
            if (m == ReactorMod.SOLAR_ARRAY && inSunlight) {
                bonus += 1.0f;
            }
        }
        return Math.round(getTier().getBaseRechargePerSec() * (1.0f + bonus));
    }

    public float getWeaponDamageMultiplier() {
        float bonus = 0.0f;
        for (ReactorMod m : getMods()) {
            bonus += m.getDamageBonus();
        }
        return 1.0f + bonus;
    }

    public float getWeaponEnergyMultiplier() {
        return hasMod(ReactorMod.OVERCLOCK_CORE) ? 1.15f : 1.0f;
    }

    public ReactorData withEnergy(int newEnergy) {
        int clamped = Math.max(0, Math.min(newEnergy, getMaxEnergy()));
        return new ReactorData(tierId, clamped, modIds);
    }

    public ReactorData addEnergy(int delta, boolean allowOvercharge) {
        int cap = allowOvercharge ? getMaxEnergy() * 2 : getMaxEnergy();
        int clamped = Math.max(0, Math.min(energy + delta, cap));
        return new ReactorData(tierId, clamped, modIds);
    }

    public boolean canConsume(int amount) {
        return energy >= amount;
    }

    public ReactorData consume(int amount) {
        return new ReactorData(tierId, Math.max(0, energy - amount), modIds);
    }

    public ReactorData withAddedMod(ReactorMod mod) {
        if (hasMod(mod) || modIds.size() >= MAX_MODS) return this;
        List<String> updated = new ArrayList<>(modIds);
        updated.add(mod.getId());
        return new ReactorData(tierId, energy, List.copyOf(updated));
    }

    public ReactorData withRemovedMod(ReactorMod mod) {
        if (!hasMod(mod)) return this;
        List<String> updated = new ArrayList<>(modIds);
        updated.remove(mod.getId());
        ReactorData next = new ReactorData(tierId, energy, List.copyOf(updated));
        return next.withEnergy(Math.min(next.energy, next.getMaxEnergy()));
    }
}
