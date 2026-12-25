package com.tfcreborn.mixin;

import com.tfcreborn.common.Mods;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class TFCRebornMixinPlugin implements IMixinConfigPlugin
{
    @Override
    public void onLoad(String mixinPackage)
    {

    }

    @Override
    public String getRefMapperConfig()
    {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        if (mixinClassName.endsWith("EndoFrameBlockEntityTFC"))
        {
            return Mods.BOTANIA.isLoaded();
        }

        if (mixinClassName.endsWith("CokeOvenLogicMixin") || mixinClassName.endsWith("CokeOvenRecipeCategoryMixin"))
        {
            return Mods.IMMERSIVE_ENGINEERING.isLoaded() && Mods.RAILCRAFT_REBORN.isLoaded();
        }

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets)
    {

    }

    @Override
    public List<String> getMixins()
    {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {

    }
}
