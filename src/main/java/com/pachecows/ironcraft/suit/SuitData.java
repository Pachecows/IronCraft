package com.pachecows.ironcraft.suit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.ArrayList;
import java.util.List;

public record SuitData(
    String suitName,
    String alloyId,
    String paintId,
    String scaleId,
    List<String> weaponIds,
    List<String> abilityIds,
    int activeWeaponIndex,
    boolean flightEnabled,
    boolean shieldEnabled,
    boolean stealthEnabled,
    boolean blockDestruction,
    int customPrimaryRgb,
    int customSecondaryRgb,
    int customGlowRgb,
    int suitXp,
    int flightMode
) {
    public SuitData(String suitName, String alloyId, String paintId, String scaleId,
                    List<String> weaponIds, List<String> abilityIds, int activeWeaponIndex,
                    boolean flightEnabled, boolean shieldEnabled, boolean stealthEnabled, boolean blockDestruction,
                    int customPrimaryRgb, int customSecondaryRgb, int customGlowRgb, int suitXp) {
        this(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex,
            flightEnabled, shieldEnabled, stealthEnabled, blockDestruction,
            customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp, 0);
    }

    public static final int FLIGHT_NORMAL = 0;
    public static final int FLIGHT_FAST = 1;
    public static final int FLIGHT_SUPERSONIC = 2;

    public static final SuitData DEFAULT = new SuitData(
        "Mark Custom",
        SuitAlloy.GOLD_TITANIUM.getId(),
        SuitPaint.CLASSIC_RED_GOLD.getId(),
        SuitScale.STANDARD.getId(),
        List.of(SuitWeapon.REPULSOR.getId()),
        List.of(SuitAbility.FLIGHT.getId(), SuitAbility.JARVIS_HUD.getId()),
        0,
        false, false, false, false,
        -1, -1, -1, 0, 0
    );

    public static final Codec<SuitData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("suit_name").forGetter(SuitData::suitName),
        Codec.STRING.fieldOf("alloy").forGetter(SuitData::alloyId),
        Codec.STRING.fieldOf("paint").forGetter(SuitData::paintId),
        Codec.STRING.optionalFieldOf("scale", SuitScale.STANDARD.getId()).forGetter(SuitData::scaleId),
        Codec.STRING.listOf().fieldOf("weapons").forGetter(SuitData::weaponIds),
        Codec.STRING.listOf().fieldOf("abilities").forGetter(SuitData::abilityIds),
        Codec.INT.fieldOf("active_weapon").forGetter(SuitData::activeWeaponIndex),
        Codec.BOOL.fieldOf("flight").forGetter(SuitData::flightEnabled),
        Codec.BOOL.fieldOf("shield").forGetter(SuitData::shieldEnabled),
        Codec.BOOL.fieldOf("stealth").forGetter(SuitData::stealthEnabled),
        Codec.BOOL.optionalFieldOf("block_destruction", false).forGetter(SuitData::blockDestruction),
        Codec.INT.optionalFieldOf("custom_primary", -1).forGetter(SuitData::customPrimaryRgb),
        Codec.INT.optionalFieldOf("custom_secondary", -1).forGetter(SuitData::customSecondaryRgb),
        Codec.INT.optionalFieldOf("custom_glow", -1).forGetter(SuitData::customGlowRgb),
        Codec.INT.optionalFieldOf("suit_xp", 0).forGetter(SuitData::suitXp),
        Codec.INT.optionalFieldOf("flight_mode", 0).forGetter(SuitData::flightMode)
    ).apply(instance, SuitData::new));

    public static final PacketCodec<ByteBuf, SuitData> PACKET_CODEC = PacketCodec.of(
        (v, buf) -> {
            PacketCodecs.STRING.encode(buf, v.suitName);
            PacketCodecs.STRING.encode(buf, v.alloyId);
            PacketCodecs.STRING.encode(buf, v.paintId);
            PacketCodecs.STRING.encode(buf, v.scaleId);
            PacketCodecs.STRING.collect(PacketCodecs.toList()).encode(buf, v.weaponIds);
            PacketCodecs.STRING.collect(PacketCodecs.toList()).encode(buf, v.abilityIds);
            PacketCodecs.VAR_INT.encode(buf, v.activeWeaponIndex);
            PacketCodecs.BOOLEAN.encode(buf, v.flightEnabled);
            PacketCodecs.BOOLEAN.encode(buf, v.shieldEnabled);
            PacketCodecs.BOOLEAN.encode(buf, v.stealthEnabled);
            PacketCodecs.BOOLEAN.encode(buf, v.blockDestruction);
            PacketCodecs.INTEGER.encode(buf, v.customPrimaryRgb);
            PacketCodecs.INTEGER.encode(buf, v.customSecondaryRgb);
            PacketCodecs.INTEGER.encode(buf, v.customGlowRgb);
            PacketCodecs.VAR_INT.encode(buf, v.suitXp);
            PacketCodecs.VAR_INT.encode(buf, v.flightMode);
        },
        buf -> new SuitData(
            PacketCodecs.STRING.decode(buf),
            PacketCodecs.STRING.decode(buf),
            PacketCodecs.STRING.decode(buf),
            PacketCodecs.STRING.decode(buf),
            PacketCodecs.STRING.collect(PacketCodecs.toList()).decode(buf),
            PacketCodecs.STRING.collect(PacketCodecs.toList()).decode(buf),
            PacketCodecs.VAR_INT.decode(buf),
            PacketCodecs.BOOLEAN.decode(buf),
            PacketCodecs.BOOLEAN.decode(buf),
            PacketCodecs.BOOLEAN.decode(buf),
            PacketCodecs.BOOLEAN.decode(buf),
            PacketCodecs.INTEGER.decode(buf),
            PacketCodecs.INTEGER.decode(buf),
            PacketCodecs.INTEGER.decode(buf),
            PacketCodecs.VAR_INT.decode(buf),
            PacketCodecs.VAR_INT.decode(buf)
        )
    );

    public String getFlightModeName() {
        return switch (Math.floorMod(flightMode, 3)) {
            case FLIGHT_FAST -> "FAST";
            case FLIGHT_SUPERSONIC -> "SUPERSONIC";
            default -> "NORMAL";
        };
    }

    public SuitData cycleFlightMode() {
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp, (flightMode + 1) % 3);
    }

    public static SuitData fromPreset(SuitPreset preset) {
        return new SuitData(
            preset.getDisplayName(),
            preset.getAlloy().getId(),
            preset.getPaint().getId(),
            preset.getScale().getId(),
            preset.getWeapons().stream().map(SuitWeapon::getId).toList(),
            preset.getAbilities().stream().map(SuitAbility::getId).toList(),
            0,
            false, false, false, false,
            -1, -1, -1, 0
        );
    }

    public int getMasteryLevel() {
        return 1 + Math.min(9, Math.max(0, suitXp) / 150);
    }

    public String getMasteryRoman() {
        String[] r = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return r[Math.min(9, Math.max(0, getMasteryLevel() - 1))];
    }

    public float getMasteryDamageMultiplier() {
        return 1.0f + (getMasteryLevel() - 1) * 0.04f;
    }

    public float getMasteryEnergyMultiplier() {
        return Math.max(0.70f, 1.0f - (getMasteryLevel() - 1) * 0.03f);
    }

    public SuitData withAddedXp(int delta) {
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp + delta);
    }

    public SuitAlloy getAlloy() { return SuitAlloy.byId(alloyId); }
    public SuitPaint getPaint() { return SuitPaint.byId(paintId); }
    public SuitScale getScale() { return SuitScale.byId(scaleId); }

    public int getPrimaryColor() { return customPrimaryRgb >= 0 ? (customPrimaryRgb & 0xFFFFFF) : getPaint().getPrimaryColor(); }
    public int getSecondaryColor() { return customSecondaryRgb >= 0 ? (customSecondaryRgb & 0xFFFFFF) : getPaint().getSecondaryColor(); }
    public int getGlowColor() { return customGlowRgb >= 0 ? (customGlowRgb & 0xFFFFFF) : getPaint().getGlowColor(); }

    public List<SuitWeapon> getWeapons() {
        List<SuitWeapon> out = new ArrayList<>();
        for (String id : weaponIds) {
            SuitWeapon w = SuitWeapon.byId(id);
            if (w != null) out.add(w);
        }
        return out;
    }

    public List<SuitAbility> getAbilities() {
        List<SuitAbility> out = new ArrayList<>();
        for (String id : abilityIds) {
            SuitAbility a = SuitAbility.byId(id);
            if (a != null) out.add(a);
        }
        return out;
    }

    public boolean hasWeapon(SuitWeapon weapon) { return weaponIds.contains(weapon.getId()); }
    public boolean hasAbility(SuitAbility ability) { return abilityIds.contains(ability.getId()); }

    public SuitWeapon getActiveWeapon() {
        List<SuitWeapon> list = getWeapons();
        if (list.isEmpty()) return null;
        return list.get(Math.floorMod(activeWeaponIndex, list.size()));
    }

    public SuitData withAlloy(SuitAlloy alloy) {
        return new SuitData(suitName, alloy.getId(), paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp);
    }

    public SuitData withPaint(SuitPaint paint) {
        // Applying a preset paint resets custom RGB overrides so the preset shows cleanly
        return new SuitData(suitName, alloyId, paint.getId(), scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, -1, -1, -1, suitXp);
    }

    public SuitData withCustomColor(int channel, int rgb) {
        int c = rgb & 0xFFFFFF;
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction,
            channel == 0 ? c : customPrimaryRgb,
            channel == 1 ? c : customSecondaryRgb,
            channel == 2 ? c : customGlowRgb, suitXp);
    }

    public SuitData withScale(SuitScale scale) {
        return new SuitData(suitName, alloyId, paintId, scale.getId(), weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp);
    }

    public SuitData toggleWeapon(SuitWeapon weapon) {
        List<String> updated = new ArrayList<>(weaponIds);
        if (updated.contains(weapon.getId())) updated.remove(weapon.getId());
        else updated.add(weapon.getId());
        int nextIdx = updated.isEmpty() ? 0 : Math.min(activeWeaponIndex, updated.size() - 1);
        return new SuitData(suitName, alloyId, paintId, scaleId, List.copyOf(updated), abilityIds, nextIdx, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp);
    }

    public SuitData toggleAbility(SuitAbility ability) {
        List<String> updated = new ArrayList<>(abilityIds);
        if (updated.contains(ability.getId())) updated.remove(ability.getId());
        else updated.add(ability.getId());
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, List.copyOf(updated), activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp);
    }

    public SuitData cycleWeapon() {
        if (weaponIds.isEmpty()) return this;
        int next = (activeWeaponIndex + 1) % weaponIds.size();
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, next, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp);
    }

    public SuitData withActiveWeaponIndex(int idx) {
        if (weaponIds.isEmpty()) return this;
        int clamped = Math.floorMod(idx, weaponIds.size());
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, clamped, flightEnabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp);
    }

    public SuitData withFlight(boolean enabled) {
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, enabled, shieldEnabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp, flightMode);
    }

    public SuitData withShield(boolean enabled) {
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, enabled, stealthEnabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp, flightMode);
    }

    public SuitData withStealth(boolean enabled) {
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, enabled, blockDestruction, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp, flightMode);
    }

    public SuitData withBlockDestruction(boolean enabled) {
        return new SuitData(suitName, alloyId, paintId, scaleId, weaponIds, abilityIds, activeWeaponIndex, flightEnabled, shieldEnabled, stealthEnabled, enabled, customPrimaryRgb, customSecondaryRgb, customGlowRgb, suitXp, flightMode);
    }
}
