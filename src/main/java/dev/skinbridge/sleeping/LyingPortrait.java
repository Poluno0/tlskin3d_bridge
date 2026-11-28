package dev.skinbridge.sleeping;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Рисует лежащего человечка из скина (плоская «бумажная кукла», повёрнутая на 90°), с внешним слоем одежды.
 * Заменяет статичную картинку pl_sleep.png в окне осмотра тела.
 */
public final class LyingPortrait {
    private LyingPortrait() {
    }

    private static void part(GuiGraphics g, ResourceLocation skin, int x, int y, int w, int h, int u, int v) {
        g.blit(skin, x, y, w, h, (float) u, (float) v, w, h, 64, 64);
    }

    /** cx, cy: центр рисунка в координатах экрана. Размер: 64x32 пикселя. */
    public static void render(GuiGraphics g, ResourceLocation skin, int cx, int cy) {
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(cx, cy, 0);
        ps.mulPose(Axis.ZP.rotationDegrees(-90.0F)); // голова вверх -> голова влево
        ps.scale(2.0F, 2.0F, 1.0F);                  // 1 пиксель скина = 2 пикселя экрана
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // кукла: x от -8 до 8, y от -16 до 16
        part(g, skin, -4, -16, 8, 8, 8, 8);    // голова
        part(g, skin, -4, -8, 8, 12, 20, 20);  // тело
        part(g, skin, -8, -8, 4, 12, 44, 20);  // правая рука
        part(g, skin, 4, -8, 4, 12, 36, 52);   // левая рука
        part(g, skin, -4, 4, 4, 12, 4, 20);    // правая нога
        part(g, skin, 0, 4, 4, 12, 20, 52);    // левая нога
        part(g, skin, -4, -16, 8, 8, 40, 8);   // шапка (внешний слой головы)
        part(g, skin, -4, -8, 8, 12, 20, 36);  // куртка
        part(g, skin, -8, -8, 4, 12, 44, 36);  // правый рукав
        part(g, skin, 4, -8, 4, 12, 52, 52);   // левый рукав
        part(g, skin, -4, 4, 4, 12, 4, 36);    // правая штанина
        part(g, skin, 0, 4, 4, 12, 4, 52);     // левая штанина
        RenderSystem.disableBlend();
        ps.popPose();
    }
}
