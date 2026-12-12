package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, KizilMod.MODID);

    /** Несварение: запрещает есть (пить можно). Логика — в ModEvents. */
    public static final RegistryObject<MobEffect> INDIGESTION =
            EFFECTS.register("indigestion", IndigestionEffect::new);
}
