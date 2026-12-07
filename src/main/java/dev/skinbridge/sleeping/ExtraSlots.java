package dev.skinbridge.sleeping;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Общие константы и разметка дополнительных ячеек тела LeavingSleeping. */
public final class ExtraSlots {
    /** Исходный размер контейнера тела: 36 инвентарь + 4 брони. */
    public static final int ORIGINAL = 40;
    /** Левая (вторая) рука. */
    public static final int OFFHAND = 40;
    /** Первая ячейка аксессуаров Curios. */
    public static final int CURIOS_FIRST = 41;
    public static final int CURIOS_MAX = 16;
    public static final int TOTAL = CURIOS_FIRST + CURIOS_MAX;
    /** Индекс первой нашей ячейки в меню: 40 ячеек тела + 36 инвентаря игрока. */
    public static final int MENU_EXTRA_START = 76;

    public static final java.util.function.BooleanSupplier ALWAYS = () -> true;

    public static final String TAG_UUID = "uuid";
    public static final String TAG_CURIOS = "sfp_curios";

    private ExtraSlots() {
    }

    /** Занята ли эта ячейка контейнера аксессуаром (по записи в данных блока). */
    public static boolean curiosActive(BlockEntity be, int containerIndex) {
        if (be == null) {
            return false;
        }
        ListTag list = be.getPersistentData().getList(TAG_CURIOS, 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            if (t.getInt("c") == containerIndex) {
                return true;
            }
        }
        return false;
    }

    /** Тип слота Curios (например "back") для этой ячейки контейнера или null. */
    public static String curiosId(BlockEntity be, int containerIndex) {
        if (be == null) {
            return null;
        }
        ListTag list = be.getPersistentData().getList(TAG_CURIOS, 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            if (t.getInt("c") == containerIndex) {
                return t.getString("id");
            }
        }
        return null;
    }

    /** Сколько слотов аксессуаров записано в теле. */
    public static int curiosCount(BlockEntity be) {
        return be == null ? 0 : be.getPersistentData().getList(TAG_CURIOS, 10).size();
    }
}
