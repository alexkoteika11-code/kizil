package com.kizil.kizilmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, KizilMod.MODID);

    /** Звук глотка при употреблении консервов. */
    public static final RegistryObject<SoundEvent> SWALLOW = SOUNDS.register("swallow",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(KizilMod.MODID, "swallow")));

    /** Работа консервашки (5 с; кульминация с паром на 3-й секунде). */
    public static final RegistryObject<SoundEvent> CANNER = SOUNDS.register("canner",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(KizilMod.MODID, "canner")));

    /** Результат забирают из консервашки. */
    public static final RegistryObject<SoundEvent> TAKING_TIN_CAN = SOUNDS.register("taking_tin_can",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(KizilMod.MODID, "taking_tin_can")));

    public static final RegistryObject<SoundEvent> OPEN_ICECREAM = SOUNDS.register("open_icecream",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(KizilMod.MODID, "open_icecream")));

    public static final RegistryObject<SoundEvent> OPEN_JELLY = SOUNDS.register("open_jelly",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(KizilMod.MODID, "open_jelly")));

    public static final RegistryObject<SoundEvent> OPEN_HUMMUS = SOUNDS.register("open_hummus",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(KizilMod.MODID, "open_hummus")));
}
