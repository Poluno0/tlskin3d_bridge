package dev.skinbridge.sleeping;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.function.BooleanSupplier;

/** Ячейка аксессуара видна, только если у тела в этой позиции есть запись о ней. */
public final class SlotActive implements BooleanSupplier {
    private final Level level;
    private final BlockPos pos;
    private final int index;

    public SlotActive(Level level, int x, int y, int z, int index) {
        this.level = level;
        this.pos = new BlockPos(x, y, z);
        this.index = index;
    }

    @Override
    public boolean getAsBoolean() {
        return level != null && ExtraSlots.curiosActive(level.getBlockEntity(pos), index);
    }
}
