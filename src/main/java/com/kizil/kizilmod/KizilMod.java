package com.kizil.kizilmod;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;

@Mod(KizilMod.MODID)
public class KizilMod {
    public static final String MODID = "kizil";

    public KizilMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        bus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.KIZIL);
            event.accept(ModItems.DRIED_KIZIL);
            event.accept(ModItems.KIZIL_WITH_CRACKLINGS);
            event.accept(ModItems.KIZIL_CHIPS);
        }
    }
}
