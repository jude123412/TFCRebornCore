package com.tfcreborn;

import com.mojang.logging.LogUtils;
import com.tfcreborn.common.registry.PotionManifest;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(TFCRebornCore.MOD_ID)
public class TFCRebornCore
{
    public static final String MOD_ID = "tfcreborn";

    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public TFCRebornCore()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener((FMLLoadCompleteEvent event) -> {
            event.enqueueWork(PotionManifest::generate);
        });
    }
}
