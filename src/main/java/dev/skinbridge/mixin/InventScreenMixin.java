package dev.skinbridge.mixin;

import dev.skinbridge.sleeping.ExtraSlot;
import dev.skinbridge.sleeping.ExtraSlots;
import net.mcreator.sleepingforce.world.inventory.InventMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Окно осмотра тела: слева отдельные окошки (аксессуары и вторая рука), справа крупный центрированный ник
 * вместо картинки с лежащим человечком.
 */
@Mixin(targets = "net.mcreator.sleepingforce.client.gui.InventScreen", remap = false)
public abstract class InventScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    protected InventScreenMixin() {
        super(null, null, null);
    }

    private BlockEntity sfp$body() {
        if (!(this.menu instanceof InventMenu m) || Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(new BlockPos(m.x, m.y, m.z));
    }

    @Inject(method = {"m_7286_", "renderBg"}, at = @At("RETURN"), remap = false)
    private void sfp$bg(GuiGraphics g, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        // стираем старую картинку с лежащим человечком (186..250 x 44..73): ник рисуем сами
        BlockEntity be = sfp$body();
        if (be != null && !be.getPersistentData().getString("name").isEmpty()) {
            g.fill(this.leftPos + 178, this.topPos + 30, this.leftPos + 258, this.topPos + 77, 0xFFC6C6C6);
        }
        sfp$windows(g);
    }

    /** Крупный ник по центру правой колонки. */
    @Inject(method = {"m_280003_", "renderLabels"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void sfp$name(GuiGraphics g, int mouseX, int mouseY, CallbackInfo ci) {
        BlockEntity be = sfp$body();
        if (be == null) {
            return;
        }
        String name = be.getPersistentData().getString("name");
        if (name.isEmpty()) {
            return;
        }
        int w = this.font.width(name);
        float scale = Math.min(2.0F, 76.0F / Math.max(1, w));
        g.pose().pushPose();
        g.pose().translate(218.0F - w * scale / 2.0F, 52.0F - 4.5F * scale, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(this.font, name, 0, 0, 0xFF3C3C3C, false);
        g.pose().popPose();
        ci.cancel();
    }

    private static void sfp$window(GuiGraphics g, int l, int t, int r, int b) {
        g.fill(l, t, r, b, 0xFF000000);
        g.fill(l + 1, t + 1, r - 1, b - 1, 0xFFC6C6C6);
        g.fill(l + 1, t + 1, r - 2, t + 2, 0xFFFFFFFF);
        g.fill(l + 1, t + 1, l + 2, b - 2, 0xFFFFFFFF);
        g.fill(r - 2, t + 2, r - 1, b - 1, 0xFF555555);
        g.fill(l + 2, b - 2, r - 1, b - 1, 0xFF555555);
    }

    private void sfp$windows(GuiGraphics g) {
        Slot off = null;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        boolean curios = false;
        for (int i = ExtraSlots.MENU_EXTRA_START; i < this.menu.slots.size(); i++) {
            Slot s = this.menu.slots.get(i);
            if (!s.isActive()) {
                continue;
            }
            if (i == ExtraSlots.MENU_EXTRA_START) {
                off = s;
            } else {
                curios = true;
                minX = Math.min(minX, s.x);
                minY = Math.min(minY, s.y);
                maxX = Math.max(maxX, s.x + 16);
                maxY = Math.max(maxY, s.y + 16);
            }
        }
        if (curios) {
            sfp$window(g, this.leftPos + minX - 6, this.topPos + minY - 6, this.leftPos + maxX + 6, this.topPos + maxY + 6);
        }
        if (off != null) {
            // окошко второй руки примыкает снизу к окошку аксессуаров (общая граница)
            sfp$window(g, this.leftPos + off.x - 6, this.topPos + off.y - 6, this.leftPos + off.x + 22, this.topPos + off.y + 22);
        }
        for (int i = ExtraSlots.MENU_EXTRA_START; i < this.menu.slots.size(); i++) {
            Slot s = this.menu.slots.get(i);
            if (!s.isActive()) {
                continue;
            }
            int sx = this.leftPos + s.x - 1;
            int sy = this.topPos + s.y - 1;
            g.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
            g.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }
    }

    /** Подсказка над пустой ячейкой аксессуара: название типа слота. */
    @Inject(method = {"m_88315_", "render"}, at = @At("RETURN"), remap = false)
    private void sfp$tooltip(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Slot hovered = this.hoveredSlot;
        if (!(hovered instanceof ExtraSlot es) || hovered.hasItem()) {
            return;
        }
        String id = ExtraSlots.curiosId(sfp$body(), es.getSlotIndex());
        if (id == null) {
            return;
        }
        String key = "curios.identifier." + id;
        g.renderTooltip(this.font, Component.literal(I18n.exists(key) ? I18n.get(key) : id), mouseX, mouseY);
    }
}
