package com.tfcreborn.mixin.common.botania;

import net.dries007.tfc.util.Fuel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.common.block.flower.generating.EndoflameBlockEntity;

@Mixin(EndoflameBlockEntity.class)
public abstract class EndoFrameBlockEntityTFC {

    @Shadow(remap = false)
    private int burnTime;

    @Unique
    private int tfcReborn$fuelDuration;

    @Unique
    private float tfcReborn$fuelTemperature;

    @Inject(method = "getBurnTime", at = @At("HEAD"), cancellable = true, remap = false)
    private void tfcReborn$getBurnTime(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        Fuel fuel = Fuel.get(stack);

        if (fuel != null) {
            tfcReborn$fuelDuration = fuel.getDuration();
            tfcReborn$fuelTemperature = fuel.getTemperature();

            cir.setReturnValue(tfcReborn$fuelDuration);
        } else {
            cir.setReturnValue(0);
        }
    }

    @Redirect(
            method = "tickFlower",
            at = @At(
                    value = "FIELD",
                    target = "Lvazkii/botania/common/block/flower/generating/EndoflameBlockEntity;burnTime:I",
                    opcode = 181,
                    ordinal = 1
            ),
            remap = false
    )
    private void tfcReborn$setBurnTime(EndoflameBlockEntity instance, int value) {
        this.burnTime = tfcReborn$fuelDuration;
    }

    @ModifyArg(
            method = "tickFlower",
            at = @At(
                    value = "INVOKE",
                    target = "Lvazkii/botania/common/block/flower/generating/EndoflameBlockEntity;addMana(I)V"
            ),
            index = 0,
            remap = false
    )
    private int tfcReborn$modifyMana(int original) {
        if (tfcReborn$fuelTemperature < 1000) {
            return 1;
        } else if (tfcReborn$fuelTemperature < 1500) {
            return 3;
        }
        return 5;
    }

    @Inject(method = "writeToPacketNBT", at = @At("TAIL"), remap = false)
    private void tfcReborn$writeFuelData(CompoundTag tag, CallbackInfo ci) {
        tag.putFloat("tfcRebornFuelTemperature", tfcReborn$fuelTemperature);
    }

    @Inject(method = "readFromPacketNBT", at = @At("TAIL"), remap = false)
    private void tfcReborn$readFuelData(CompoundTag tag, CallbackInfo ci) {
        tfcReborn$fuelTemperature = tag.getFloat("tfcRebornFuelTemperature");
    }
}
