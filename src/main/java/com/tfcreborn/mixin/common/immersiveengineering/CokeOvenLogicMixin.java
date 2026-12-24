package com.tfcreborn.mixin.common.immersiveengineering;

import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.CokeOvenLogic;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = CokeOvenLogic.class, remap = false)
public abstract class CokeOvenLogicMixin {

    @ModifyArg(
            method = "tickServer",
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
