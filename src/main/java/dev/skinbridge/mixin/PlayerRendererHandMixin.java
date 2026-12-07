package dev.skinbridge.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Рука от первого лица: рукав (2-й слой, Skin Layers 3D) должен рисоваться в точно такой же
 * позиции, что и сама рука. С TACZ + Entity Model Features (Fresh Animations) рукав и рука
 * получают разные позы, и кубики остаются на месте. Перед отрисовкой рукава копируем позу руки.
 */
@Mixin(targets = "net.minecraft.client.renderer.entity.player.PlayerRenderer", remap = false)
public abstract class PlayerRendererHandMixin {

    @org.spongepowered.asm.mixin.Unique private static final Logger SBR_LOG = LogManager.getLogger("tlskin3dbridge");
    @org.spongepowered.asm.mixin.Unique private static final boolean SBR_DEBUG = Boolean.getBoolean("tlskin3dbridge.debugHand");
    @org.spongepowered.asm.mixin.Unique private static int sbr$counter;

    // SRG-имя ModelPart.render(PoseStack, VertexConsumer, int, int) = m_104301_ (ordinal 1 = рукав)
    @Inject(method = {"m_117775_"}, remap = false, require = 0,
            at = @At(value = "INVOKE", ordinal = 1, remap = false,
                    target = "Lnet/minecraft/client/model/geom/ModelPart;m_104301_(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
    private void sbr$syncSrg(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p,
                             ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        sbr$sync(arm, sleeve);
    }

    // то же для dev-окружения (имена Mojang)
    @Inject(method = {"renderHand"}, remap = false, require = 0,
            at = @At(value = "INVOKE", ordinal = 1, remap = false,
                    target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
    private void sbr$syncDev(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p,
                             ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        sbr$sync(arm, sleeve);
    }

    @org.spongepowered.asm.mixin.Unique
    private static void sbr$sync(ModelPart arm, ModelPart sleeve) {
        if (arm == null || sleeve == null || arm == sleeve) return;
        if (SBR_DEBUG && (sbr$counter++ % 120) == 0) {
            SBR_LOG.info("[hand] arm {} xyz=({},{},{}) rot=({},{},{}) scale=({},{},{}) | sleeve {} xyz=({},{},{}) rot=({},{},{}) scale=({},{},{})",
                    arm.getClass().getName(), arm.x, arm.y, arm.z, arm.xRot, arm.yRot, arm.zRot, arm.xScale, arm.yScale, arm.zScale,
                    sleeve.getClass().getName(), sleeve.x, sleeve.y, sleeve.z, sleeve.xRot, sleeve.yRot, sleeve.zRot, sleeve.xScale, sleeve.yScale, sleeve.zScale);
        }
        sleeve.x = arm.x;
        sleeve.y = arm.y;
        sleeve.z = arm.z;
        sleeve.xRot = arm.xRot;
        sleeve.yRot = arm.yRot;
        sleeve.zRot = arm.zRot;
        sleeve.xScale = arm.xScale;
        sleeve.yScale = arm.yScale;
        sleeve.zScale = arm.zScale;
    }
}
