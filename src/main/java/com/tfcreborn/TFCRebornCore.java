package com.tfcreborn;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(TFCRebornCore.MOD_ID)
public class TFCRebornCore
{
    public static final String MOD_ID = "tfcreborn";

    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
}
