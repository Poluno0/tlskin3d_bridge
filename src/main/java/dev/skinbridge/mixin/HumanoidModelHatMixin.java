package dev.skinbridge.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cinematic Interactions (поза у костра) двигает голову после того, как ваниль скопировала позу
 * головы в слой "шапки" (hat). Skin Layers 3D рисует 2-й слой головы именно на hat, поэтому кубики
 * оставались на месте перед головой. Повторно копируем позу головы в hat после всех остальных модов.
 */
@Mixin(targets = "net.minecraft.client.model.HumanoidModel", remap = false, priority = 1500)
public abstract class HumanoidModelHatMixin {
    @Inject(method = {"m_6973_", "setupAnim"}, at = @At("RETURN"), require = 0)
    private void sbr$syncHat(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        HumanoidModel<?> self = (HumanoidModel<?>) (Object) this;
        ModelPart head = self.head;
        ModelPart hat = self.hat;
        if (head != null && hat != null && hat != head) {
            hat.x = head.x; hat.y = head.y; hat.z = head.z;
            hat.xRot = head.xRot; hat.yRot = head.yRot; hat.zRot = head.zRot;
        }
    }
}
