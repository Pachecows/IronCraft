package com.pachecows.ironcraft.registry;

import com.pachecows.ironcraft.IronCraft;
import com.pachecows.ironcraft.entity.IronMongerEntity;
import com.pachecows.ironcraft.entity.MarvelVillainEntity;
import com.pachecows.ironcraft.entity.SentrySuitEntity;
import com.pachecows.ironcraft.entity.UltronPrimeEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {
    private static RegistryKey<EntityType<?>> key(String id) {
        return RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(IronCraft.MOD_ID, id));
    }

    public static final EntityType<SentrySuitEntity> SENTRY_SUIT = register("sentry_suit",
        EntityType.Builder.create(SentrySuitEntity::new, SpawnGroup.CREATURE).dimensions(0.75f, 1.95f).makeFireImmune());

    public static final EntityType<IronMongerEntity> IRON_MONGER = register("iron_monger",
        EntityType.Builder.create(IronMongerEntity::new, SpawnGroup.MONSTER).dimensions(1.25f, 2.9f).makeFireImmune());

    public static final EntityType<UltronPrimeEntity> ULTRON_PRIME = register("ultron_prime",
        EntityType.Builder.create(UltronPrimeEntity::new, SpawnGroup.MONSTER).dimensions(0.85f, 2.25f).makeFireImmune());

    public static final EntityType<MarvelVillainEntity> WHIPLASH = register("whiplash",
        EntityType.Builder.<MarvelVillainEntity>create((t, w) -> new MarvelVillainEntity(t, w, MarvelVillainEntity.VillainKind.WHIPLASH), SpawnGroup.MONSTER)
            .dimensions(0.75f, 2.0f).makeFireImmune());

    public static final EntityType<MarvelVillainEntity> CRIMSON_DYNAMO = register("crimson_dynamo",
        EntityType.Builder.<MarvelVillainEntity>create((t, w) -> new MarvelVillainEntity(t, w, MarvelVillainEntity.VillainKind.CRIMSON_DYNAMO), SpawnGroup.MONSTER)
            .dimensions(1.05f, 2.5f).makeFireImmune());

    public static final EntityType<MarvelVillainEntity> TITANIUM_MAN = register("titanium_man",
        EntityType.Builder.<MarvelVillainEntity>create((t, w) -> new MarvelVillainEntity(t, w, MarvelVillainEntity.VillainKind.TITANIUM_MAN), SpawnGroup.MONSTER)
            .dimensions(1.15f, 2.75f).makeFireImmune());

    public static final EntityType<MarvelVillainEntity> MANDARIN = register("mandarin",
        EntityType.Builder.<MarvelVillainEntity>create((t, w) -> new MarvelVillainEntity(t, w, MarvelVillainEntity.VillainKind.MANDARIN), SpawnGroup.MONSTER)
            .dimensions(0.75f, 2.0f).makeFireImmune());

    public static final EntityType<MarvelVillainEntity> INFINITE_ULTRON = register("infinite_ultron",
        EntityType.Builder.<MarvelVillainEntity>create((t, w) -> new MarvelVillainEntity(t, w, MarvelVillainEntity.VillainKind.INFINITE_ULTRON), SpawnGroup.MONSTER)
            .dimensions(1.1f, 2.6f).makeFireImmune());

    private static <T extends net.minecraft.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        RegistryKey<EntityType<?>> k = key(name);
        return Registry.register(Registries.ENTITY_TYPE, k, builder.build(k));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(SENTRY_SUIT, SentrySuitEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(IRON_MONGER, IronMongerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ULTRON_PRIME, UltronPrimeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WHIPLASH, MarvelVillainEntity.createAttributes(MarvelVillainEntity.VillainKind.WHIPLASH));
        FabricDefaultAttributeRegistry.register(CRIMSON_DYNAMO, MarvelVillainEntity.createAttributes(MarvelVillainEntity.VillainKind.CRIMSON_DYNAMO));
        FabricDefaultAttributeRegistry.register(TITANIUM_MAN, MarvelVillainEntity.createAttributes(MarvelVillainEntity.VillainKind.TITANIUM_MAN));
        FabricDefaultAttributeRegistry.register(MANDARIN, MarvelVillainEntity.createAttributes(MarvelVillainEntity.VillainKind.MANDARIN));
        FabricDefaultAttributeRegistry.register(INFINITE_ULTRON, MarvelVillainEntity.createAttributes(MarvelVillainEntity.VillainKind.INFINITE_ULTRON));
    }
}
