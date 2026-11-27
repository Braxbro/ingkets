package com.example.ingkets;

import com.example.ingkets.config.IngketsConfig;
import com.example.ingkets.item.IngketItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(IngketsMod.MOD_ID)
public class IngketsMod {
    public static final String MOD_ID = "ingkets";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    /** 144 mB, one ingot's worth. */
    public static final RegistryObject<Item> INGKET = ITEMS.register("ingket",
            () -> new IngketItem(new Item.Properties(), 144, false, () -> null, IngketsMod::filledIngket));

    /** The ingket holding a fluid; an ingket becomes this when filled and reverts when drained. */
    public static final RegistryObject<Item> INGKET_FILLED = ITEMS.register("ingket_filled",
            () -> new IngketItem(new Item.Properties(), 144, true, IngketsMod::emptyIngket, () -> null));

    private static Item emptyIngket() { return INGKET.get(); }
    private static Item filledIngket() { return INGKET_FILLED.get(); }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("ingkets",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ingkets"))
                    .icon(() -> INGKET.get().getDefaultInstance())
                    .displayItems((params, out) -> out.accept(INGKET.get()))
                    .build());

    public IngketsMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, IngketsConfig.SPEC);
    }
}
