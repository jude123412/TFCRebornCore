package com.tfcreborn.mixin.common.terrafirmacraft;

import net.dries007.tfc.common.blocks.devices.IngotPileBlock;
import net.dries007.tfc.util.BlockItemPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockItemPlacement.class)
public class TFCIngotPlaceSound {

    @Redirect(
            method = "postPlacement(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
            )
    )
    private void tfcreborn$playIngotPilePlacementSound(Level level, Player player, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch)
    {
        if (level.getBlockState(pos).getBlock() instanceof IngotPileBlock)
        {
            level.playSound(player, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.3F, 1.5F);
        }
        else
        {
            level.playSound(player, pos, sound, source, volume, pitch);
        }
    }
}
