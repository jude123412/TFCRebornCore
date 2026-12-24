package com.tfcreborn.mixin.common.immersiveengineering;

import blusunrize.immersiveengineering.common.util.compat.jei.cokeoven.CokeOvenRecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = CokeOvenRecipeCategory.class, remap = false)
public abstract class CokeOvenRecipeCategoryMixin {

    @ModifyArg(
            method = "setRecipe",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/fluids/FluidStack;<init>(Lnet/minecraft/world/level/material/Fluid;I)V",
                    remap = false
            ),
            index = 0
    )
    private Fluid tfcreborn$replaceCreosote(Fluid original) {
        return ForgeRegistries.FLUIDS.getValue(new ResourceLocation("railcraft", "creosote"));
    }
}
