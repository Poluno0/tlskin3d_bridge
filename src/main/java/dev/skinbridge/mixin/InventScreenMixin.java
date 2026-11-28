package dev.skinbridge.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Рисует рамки под нашими ячейками (в текстуре окна для них места нет). */
@Mixin(targets = "net.mcreator.sleepingforce.client.gui.InventScreen", remap = false)
public abstract class InventScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    protected InventScreenMixin() {
        super(null, null, null);
    }

    @Inject(method = {"m_7286_", "renderBg"}, at = @At("RETURN"), remap = false)
    private void sfp$frames(GuiGraphics g, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = 0, maxY = 0;
        boolean anyCurios = false;
        for (int i = 76; i < this.menu.slots.size(); i++) {
            Slot s = this.menu.slots.get(i);
            if (!s.isActive()) {
                continue;
            }
            if (i > 76) {
                anyCurios = true;
                minX = Math.min(minX, s.x);
                minY = Math.min(minY, s.y);
                maxX = Math.max(maxX, s.x + 16);
                maxY = Math.max(maxY, s.y + 16);
            }
        }
        if (anyCurios) {
            int l = this.leftPos + minX - 6;
            int t = this.topPos + minY - 6;
            int r = this.leftPos + maxX + 6;
            int b = this.topPos + maxY + 6;
            g.fill(l, t, r, b, 0xFF000000);
            g.fill(l + 1, t + 1, r - 1, b - 1, 0xFFC6C6C6);
            g.fill(l + 1, t + 1, r - 2, t + 2, 0xFFFFFFFF);
            g.fill(l + 1, t + 1, l + 2, b - 2, 0xFFFFFFFF);
        }
        for (int i = 76; i < this.menu.slots.size(); i++) {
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
}
