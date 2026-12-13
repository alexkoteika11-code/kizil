package com.kizil.kizilmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Плотный туман в наших биомах (плавно появляется и исчезает). */
@Mod.EventBusSubscriber(modid = KizilMod.MODID, value = Dist.CLIENT)
public class FogEvents {
    private static final float DENSE_FAR = 72.0F;
    private static float strength = 0.0F;

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Holder<Biome> biome = mc.level.getBiome(event.getCamera().getBlockPosition());
        boolean inside = biome.is(ModBiomes.KIZIL_VALLEY) || biome.is(ModBiomes.CRIMSON_STRONGHOLD);
        strength += ((inside ? 1.0F : 0.0F) - strength) * 0.01F;
        if (strength < 0.01F) {
            return;
        }
        float far = event.getFarPlaneDistance();
        float near = event.getNearPlaneDistance();
        event.setFarPlaneDistance(far + (Math.min(far, DENSE_FAR) - far) * strength);
        event.setNearPlaneDistance(near * (1.0F - 0.85F * strength));
        event.setCanceled(true);
    }
}
