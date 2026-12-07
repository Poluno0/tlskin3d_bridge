package dev.skinbridge.mixin;

import dev.skinbridge.sleeping.ExtraSlots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Увеличивает контейнер тела с 40 до 57 ячеек (+ вторая рука, +16 аксессуаров). Старые тела грузятся как раньше. */
@Mixin(targets = "net.mcreator.sleepingforce.block.entity.SleepPlayerTileEntity", remap = false)
public abstract class SleepPlayerTileEntityMixin {
    /** Сам список предметов в теле создаётся на 40 ячеек — без этого ячейка №40 (вторая рука) вылетала с IndexOutOfBounds. */
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = 40), remap = false)
    private int sfp$listSize(int original) {
        return ExtraSlots.TOTAL;
    }

    @Inject(method = {"m_6643_", "getContainerSize"}, at = @At("RETURN"), cancellable = true, remap = false)
    private void sfp$size(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ExtraSlots.TOTAL);
    }
}
