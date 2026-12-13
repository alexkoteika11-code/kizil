package com.kizil.kizilmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public class ModBiomes {
    public static final ResourceKey<Biome> KIZIL_VALLEY = key("kizil_valley");
    public static final ResourceKey<Biome> CRIMSON_STRONGHOLD = key("crimson_stronghold");

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, new ResourceLocation(KizilMod.MODID, name));
    }
}
