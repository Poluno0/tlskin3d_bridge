package dev.skinbridge.sleeping;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.function.BooleanSupplier;

/** Дополнительная ячейка меню тела (вторая рука или аксессуар). */
public class ExtraSlot extends SlotItemHandler {
    private final BooleanSupplier active;
    private final boolean allowPlace;

    public ExtraSlot(IItemHandler handler, int index, int x, int y, boolean allowPlace, BooleanSupplier active) {
        super(handler, index, x, y);
        this.allowPlace = allowPlace;
        this.active = active;
    }

    @Override
    public boolean isActive() {
        return active.getAsBoolean();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return allowPlace;
    }
}
