package dev.skinbridge.mixin;

import dev.skinbridge.sleeping.ExtraSlot;
import dev.skinbridge.sleeping.ExtraSlots;
import dev.skinbridge.sleeping.SlotActive;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Меню осмотра тела: добавляет ячейку второй руки (рядом с бронёй) и ячейки аксессуаров.
 * Работает и на клиенте, и на сервере, поэтому мод должен стоять и там, и там.
 */
@Mixin(targets = "net.mcreator.sleepingforce.world.inventory.InventMenu", remap = false)
public abstract class InventMenuMixin extends AbstractContainerMenu {
    @Shadow
    private IItemHandler internal;
    @Shadow
    @Final
    public Level world;
    @Shadow
    public int x;
    @Shadow
    public int y;
    @Shadow
    public int z;

    protected InventMenuMixin() {
        super(null, 0);
    }

    /** Запасной обработчик на 40 ячеек (когда меню открыто без тела) тоже делаем нужного размера. */
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = 40), remap = false)
    private int sfp$handlerSize(int original) {
        return ExtraSlots.TOTAL;
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void sfp$addSlots(int id, Inventory inv, FriendlyByteBuf buf, CallbackInfo ci) {
        if (this.internal == null) {
            return;
        }
        // Окошки слева от основного окна (как в инвентаре игрока): сверху аксессуары, под ними вторая рука.
        int count = 0;
        if (this.world != null) {
            count = ExtraSlots.curiosCount(this.world.getBlockEntity(new net.minecraft.core.BlockPos(this.x, this.y, this.z)));
        }
        int rows = Math.min(count, 8);
        int offY = rows > 0 ? 9 + rows * 18 + 9 : 9;
        ExtraSlot off = new ExtraSlot(this.internal, ExtraSlots.OFFHAND, -28, offY, true, ExtraSlots.ALWAYS);
        off.setBackground(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
        this.addSlot(off);
        net.minecraft.world.level.block.entity.BlockEntity be0 = this.world == null ? null
                : this.world.getBlockEntity(new net.minecraft.core.BlockPos(this.x, this.y, this.z));
        for (int k = 0; k < ExtraSlots.CURIOS_MAX; k++) {
            int idx = ExtraSlots.CURIOS_FIRST + k;
            this.addSlot(new ExtraSlot(this.internal, idx, -28 - (k / 8) * 18, 9 + (k % 8) * 18, false,
                    new SlotActive(this.world, this.x, this.y, this.z, idx)).curios(ExtraSlots.curiosId(be0, idx)));
        }
    }

    /** Shift+клик по нашей ячейке: переложить предмет в инвентарь игрока. */
    @Inject(method = {"m_7648_", "quickMoveStack"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void sfp$quickMove(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (index < ExtraSlots.MENU_EXTRA_START || index >= this.slots.size()) {
            return;
        }
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (!this.moveItemStackTo(stack, ExtraSlots.ORIGINAL, ExtraSlots.MENU_EXTRA_START, true)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        cir.setReturnValue(copy);
    }
}
