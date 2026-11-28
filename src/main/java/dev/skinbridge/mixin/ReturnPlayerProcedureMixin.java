package dev.skinbridge.mixin;

import dev.skinbridge.sleeping.GhostCache;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Окно осмотра рисует результат этой процедуры; по умолчанию это сам смотрящий. Подменяем на владельца тела. */
@Mixin(targets = "net.mcreator.sleepingforce.procedures.ReturnPlayerProcedure", remap = false)
public abstract class ReturnPlayerProcedureMixin {
    @Inject(method = "execute(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/entity/Entity;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private static void sfp$owner(Entity entity, CallbackInfoReturnable<Entity> cir) {
        cir.setReturnValue(GhostCache.forScreen(cir.getReturnValue()));
    }
}
