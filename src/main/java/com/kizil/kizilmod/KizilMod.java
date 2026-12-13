package com.kizil.kizilmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import terrablender.api.Regions;

@Mod(KizilMod.MODID)
public class KizilMod {
    public static final String MODID = "kizil";

    public KizilMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModEntities.ENTITY_TYPES.register(bus);
        bus.addListener(this::commonSetup);
        bus.addListener(this::addCreative);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // вес региона: чем больше, тем больше мира занимают наши биомы
            Regions.register(new ModRegion(new ResourceLocation(MODID, "overworld"), 4));
            ComposterBlock.COMPOSTABLES.put(ModItems.KIZIL.get(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModItems.KIZIL_BRANCH.get(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModItems.CHICORY.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModItems.KIZIL_LEAVES.get(), 0.3F);
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.KIZIL);
            event.accept(ModItems.DRIED_KIZIL);
            event.accept(ModItems.KIZIL_WITH_CRACKLINGS);
            event.accept(ModItems.KIZIL_CHIPS);
            event.accept(ModItems.CHURCH_HEMATOGEN);
            event.accept(ModItems.STEAMED_MONASTIC_OAT_RUSK);
            event.accept(ModItems.KIZIL_ICECREAM);
            event.accept(ModItems.KUTYA);
            event.accept(ModItems.LARGE_SWEET_KUTYA);
            event.accept(ModItems.BEEF_TAPEWORM);
            event.accept(ModItems.CHICORY);
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.KIZIL_LOG);
            event.accept(ModItems.KIZIL_LEAVES);
            event.accept(ModItems.KIZIL_BRANCH);
            event.accept(ModItems.CHICORY);
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModItems.RUSK_BRICKS);
            event.accept(ModItems.RUSK_BRICK_STAIRS);
            event.accept(ModItems.RUSK_BRICK_SLAB);
            event.accept(ModItems.RUSK_BRICK_FENCE);
            event.accept(ModItems.KIZIL_BLOCK);
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.RUSK_BRICK);
            event.accept(ModItems.MEGA_SEED);
            event.accept(ModItems.KIZILISCHE);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.KIZIL_ARROW);
        }
    }
}
