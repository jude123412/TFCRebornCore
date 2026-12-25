package com.tfcreborn.common;

import net.minecraftforge.fml.loading.FMLLoader;

public enum Mods
{

    BOTANIA("botania"), IMMERSIVE_ENGINEERING("immersiveengineering"), RAILCRAFT_REBORN("railcraft");

    private final String modId;

    Mods(String modId)
    {
        this.modId = modId;
    }

    public String getModId()
    {
        return modId;
    }

    public boolean isLoaded()
    {
        return FMLLoader.getLoadingModList().getModFileById(modId) != null;
    }
}
