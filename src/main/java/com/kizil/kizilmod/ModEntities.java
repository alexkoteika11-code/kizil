package com.kizil.kizilmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, KizilMod.MODID);

    public static final RegistryObject<EntityType<ThrownKizilische>> KIZILISCHE = ENTITY_TYPES.register("kizilische",
            () -> EntityType.Builder.<ThrownKizilische>of(ThrownKizilische::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("kizilische"));

    public static final RegistryObject<EntityType<KizilArrow>> KIZIL_ARROW = ENTITY_TYPES.register("kizil_arrow",
            () -> EntityType.Builder.<KizilArrow>of(KizilArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("kizil_arrow"));
}
