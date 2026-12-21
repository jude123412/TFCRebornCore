package com.tfcreborn.mixin.common.terrafirmacraft;

import net.dries007.tfc.util.InteractionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InteractionManager.class)
public class TFCIngotPileSound {

    @Redirect(
            method = "doIngotPiling",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/dries007/tfc/util/Helpers;playPlaceSound(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"
            ),
            remap = false
    )
    private static void tfcreborn$playIngotPileSound(LevelAccessor level, BlockPos pos, BlockState state)
    {
        level.playSound(
                null,
                pos,
                SoundEvents.ANVIL_PLACE,
                SoundSource.BLOCKS,
                0.3F,
                1.5F
        );
    }
}
