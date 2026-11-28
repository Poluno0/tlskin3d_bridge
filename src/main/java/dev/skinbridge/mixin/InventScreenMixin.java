package dev.skinbridge.mixin;

import com.mojang.authlib.GameProfile;
import dev.skinbridge.SkinResolver;
import dev.skinbridge.sleeping.ExtraSlot;
import dev.skinbridge.sleeping.ExtraSlots;
import dev.skinbridge.sleeping.LyingPortrait;
import net.mcreator.sleepingforce.world.inventory.InventMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Окно осмотра тела: пристраивает справа панель (вторая рука + аксессуары) и рисует
 * лежащего человечка со скином владельца вместо статичной картинки.
 */
@Mixin(targets = "net.mcreator.sleepingforce.client.gui.InventScreen", remap = false)
public abstract class InventScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    protected InventScreenMixin() {
        super(null, null, null);
    }

    @Inject(method = {"m_7286_", "renderBg"}, at = @At("RETURN"), remap = false)
    private void sfp$bg(GuiGraphics g, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        sfp$portrait(g);
        sfp$panel(g);
    }

    private void sfp$portrait(GuiGraphics g) {
        if (!(this.menu instanceof InventMenu m)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        BlockEntity be = mc.level.getBlockEntity(new BlockPos(m.x, m.y, m.z));
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        GameProfile profile = SkinResolver.profileFor(data.getString("name"), data.getString(ExtraSlots.TAG_UUID));
        if (profile == null) {
            return;
        }
        // стираем старую картинку (она занимает 186..250 x 44..73) и рисуем свою
        g.fill(this.leftPos + 186, this.topPos + 44, this.leftPos + 250, this.topPos + 77, 0xFFC6C6C6);
        LyingPortrait.render(g, SkinResolver.skinOf(profile), this.leftPos + 218, this.topPos + 60);
    }

    private void sfp$panel(GuiGraphics g) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = 0, maxY = 0;
        boolean any = false;
        for (int i = ExtraSlots.MENU_EXTRA_START; i < this.menu.slots.size(); i++) {
            Slot s = this.menu.slots.get(i);
            if (!s.isActive()) {
                continue;
            }
            any = true;
            minX = Math.min(minX, s.x);
            minY = Math.min(minY, s.y);
            maxX = Math.max(maxX, s.x + 16);
            maxY = Math.max(maxY, s.y + 16);
        }
        if (!any) {
            return;
        }
        int l = this.leftPos + 262;
        int t = this.topPos + 3;
        int r = this.leftPos + maxX + 6;
        int b = this.topPos + maxY + 6;
        g.fill(l, t, r, b, 0xFF000000);                  // чёрная обводка сверху, справа, снизу
        g.fill(l, t + 1, r - 1, b - 1, 0xFFC6C6C6);      // серая панель, слева без обводки (сливается с окном)
        g.fill(l, t + 1, r - 2, t + 2, 0xFFFFFFFF);      // светлая верхняя кромка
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
        if (!(hovered instanceof ExtraSlot es) || hovered.hasItem()
                || !(this.menu instanceof InventMenu m) || Minecraft.getInstance().level == null) {
            return;
        }
        BlockEntity be = Minecraft.getInstance().level.getBlockEntity(new BlockPos(m.x, m.y, m.z));
        String id = ExtraSlots.curiosId(be, es.getSlotIndex());
        if (id == null) {
            return;
        }
        String key = "curios.identifier." + id;
        g.renderTooltip(this.font, Component.literal(I18n.exists(key) ? I18n.get(key) : id), mouseX, mouseY);
    }
}
