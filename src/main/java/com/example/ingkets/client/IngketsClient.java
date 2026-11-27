package com.example.ingkets.client;

import com.example.ingkets.IngketsMod;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.DynamicFluidContainerModel;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IngketsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class IngketsClient {
    private static final ResourceLocation DRIP_MODEL = new ResourceLocation(IngketsMod.MOD_ID, "item/ingket_filled_drip");
    private static final ModelResourceLocation REGULAR_MODEL =
            new ModelResourceLocation(new ResourceLocation(IngketsMod.MOD_ID, "ingket_filled"), "inventory");

    private static final Logger LOGGER = LogUtils.getLogger();

    private IngketsClient() {}

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        // Tints the fluid layer (tint index 1) with the contained fluid's color.
        event.register(new DynamicFluidContainerModel.Colors(), IngketsMod.INGKET_FILLED.get());
    }

    @SubscribeEvent
    public static void onReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new DripFluids());
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        event.register(DRIP_MODEL);
    }

    @SubscribeEvent
    public static void onModifyBaking(ModelEvent.ModifyBakingResult event) {
        BakedModel regular = event.getModels().get(REGULAR_MODEL);
        BakedModel drip = event.getModels().get(DRIP_MODEL);
        if (regular != null && drip != null) {
            event.getModels().put(REGULAR_MODEL, new DripAwareModel(regular, drip));
            LOGGER.info("Installed drip-aware ingket model");
        } else {
            LOGGER.warn("Could not install drip-aware ingket model: regular={} drip={}. Ingket-ish model keys: {}",
                    regular != null, drip != null,
                    event.getModels().keySet().stream().filter(k -> k.toString().contains("ingket")).toList());
        }
    }
}
