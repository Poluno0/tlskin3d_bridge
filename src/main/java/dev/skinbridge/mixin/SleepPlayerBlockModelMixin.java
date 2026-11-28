package dev.skinbridge.mixin;

import dev.skinbridge.SkinResolver;
import net.mcreator.sleepingforce.block.entity.SleepPlayerTileEntity;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * LeavingSleeping: у лежащего тела всегда стоит текстура steve.png. Подставляем скин игрока по нику,
 * который мод хранит в данных блока ("name"). Модель в моде уже содержит второй слой одежды (внешние кубы),
 * так что достаточно подменить текстуру.
 */
@Mixin(targets = "net.mcreator.sleepingforce.block.model.SleepPlayerBlockModel", remap = false)
public abstract class SleepPlayerBlockModelMixin {
    @Inject(method = "getTextureResource(Lnet/mcreator/sleepingforce/block/entity/SleepPlayerTileEntity;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void skinbridge$sleeperSkin(SleepPlayerTileEntity be, CallbackInfoReturnable<ResourceLocation> cir) {
        String name = be.getPersistentData().getString("name");
        String uuid = be.getPersistentData().getString("uuid");
        cir.setReturnValue(SkinResolver.forSleeper(name, uuid, cir.getReturnValue()));
    }
}
