package dev.skinbridge.mixin;

import dev.skinbridge.SkinResolver;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Список игроков (Tab), Chat Heads и Simple Voice Chat берут скин через PlayerInfo.getSkinLocation().
 * Подменяем результат на скин TL Skin Cape, если он уже загружен.
 * m_105337_ = getSkinLocation в обфусцированных именах Forge (в игре работает именно оно).
 */
@Mixin(targets = "net.minecraft.client.multiplayer.PlayerInfo", remap = false)
public abstract class PlayerInfoMixin {
    @Inject(method = {"m_105337_", "getSkinLocation"}, at = @At("RETURN"), cancellable = true, remap = false)
    private void skinbridge$tlSkin(CallbackInfoReturnable<ResourceLocation> cir) {
        cir.setReturnValue(SkinResolver.forPlayerInfo((PlayerInfo) (Object) this, cir.getReturnValue()));
    }
}
