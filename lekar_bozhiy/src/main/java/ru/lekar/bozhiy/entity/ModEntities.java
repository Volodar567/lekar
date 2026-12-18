package ru.lekar.bozhiy.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.lekar.bozhiy.LekarMod;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, LekarMod.MODID);
    public static final RegistryObject<EntityType<MadnessBladeEntity>> MADNESS_BLADE = ENTITIES.register(
            "madness_blade_manifestation", () -> EntityType.Builder.<MadnessBladeEntity>of(MadnessBladeEntity::new, MobCategory.MISC)
                    .sized(0.8F, 2.8F).clientTrackingRange(10).updateInterval(1).fireImmune().build("madness_blade_manifestation"));
    private ModEntities() {}
    public static void register(IEventBus bus) { ENTITIES.register(bus); }
}
