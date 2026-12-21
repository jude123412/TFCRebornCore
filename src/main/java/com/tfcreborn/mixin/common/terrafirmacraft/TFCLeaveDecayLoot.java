package com.tfcreborn.mixin.common.terrafirmacraft;

import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TFCLeavesBlock.class)
public abstract class TFCLeaveDecayLoot {

  @Inject(
      method = "randomTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
  private void tfcreborn$dropDecayLootRandomTick(
      BlockState state, ServerLevel level, BlockPos pos, RandomSource rand, CallbackInfo ci) {
    Block.dropResources(state, level, pos);
  }

  @Inject(
      method = "tick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
  private void tfcreborn$dropDecayLootTick(
      BlockState state, ServerLevel level, BlockPos pos, RandomSource rand, CallbackInfo ci) {
    Block.dropResources(state, level, pos);
  }
}
