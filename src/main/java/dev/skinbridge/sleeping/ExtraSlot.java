package dev.skinbridge.sleeping;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.function.BooleanSupplier;

/** Дополнительная ячейка меню тела (вторая рука или аксессуар). */
public class ExtraSlot extends SlotItemHandler {
    private final BooleanSupplier active;
    private final boolean allowPlace;
    private String curiosId;

    public ExtraSlot(IItemHandler handler, int index, int x, int y, boolean allowPlace, BooleanSupplier active) {
        super(handler, index, x, y);
        this.allowPlace = allowPlace;
        this.active = active;
    }

    @Override
    public boolean isActive() {
        return active.getAsBoolean();
    }

    /** Слот аксессуара: класть можно предметы с тегом curios:<id> или curios:curio. */
    public ExtraSlot curios(String id) {
        this.curiosId = id;
        return this;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (allowPlace) {
            return true;
        }
        if (curiosId == null || curiosId.isEmpty() || stack.isEmpty()) {
            return false;
        }
        return stack.is(TagKey.create(Registries.ITEM, new ResourceLocation("curios", curiosId)))
                || stack.is(TagKey.create(Registries.ITEM, new ResourceLocation("curios", "curio")));
    }
}
