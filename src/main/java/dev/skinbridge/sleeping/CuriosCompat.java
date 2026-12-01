package dev.skinbridge.sleeping;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Map;
import java.util.TreeMap;

/**
 * Работа с Curios. Этот класс нельзя трогать, если Curios не установлен
 * (проверка ModList делается снаружи, в SleepExtrasServer).
 */
public final class CuriosCompat {
    private CuriosCompat() {
    }

    /** Переносит надетые аксессуары игрока в ячейки тела, возвращает карту «ячейка тела -> слот Curios». */
    static ListTag take(Player player, Container body) {
        ListTag out = new ListTag();
        int[] next = {ExtraSlots.CURIOS_FIRST};
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            // В запись попадают ВСЕ слоты (и пустые), чтобы окно тела показывало то же, что инвентарь игрока.
            for (Map.Entry<String, ICurioStacksHandler> e : new TreeMap<>(inv.getCurios()).entrySet()) {
                IDynamicStackHandler stacks = e.getValue().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    if (next[0] >= ExtraSlots.TOTAL) {
                        return;
                    }
                    ItemStack s = stacks.getStackInSlot(i);
                    if (!s.isEmpty()) {
                        body.setItem(next[0], s.copy());
                        stacks.setStackInSlot(i, ItemStack.EMPTY);
                    }
                    CompoundTag t = new CompoundTag();
                    t.putString("id", e.getKey());
                    t.putInt("i", i);
                    t.putInt("c", next[0]);
                    out.add(t);
                    next[0]++;
                }
            }
        });
        return out;
    }

    /** Возвращает аксессуары из тела в слоты Curios; что не влезло, кладёт в инвентарь. */
    static void give(Player player, Container body, ListTag list) {
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            Map<String, ICurioStacksHandler> map = inv.getCurios();
            for (int n = 0; n < list.size(); n++) {
                CompoundTag t = list.getCompound(n);
                int idx = t.getInt("c");
                ItemStack s = body.getItem(idx);
                if (s.isEmpty()) {
                    continue;
                }
                ICurioStacksHandler h = map.get(t.getString("id"));
                int slot = t.getInt("i");
                if (h != null && slot < h.getSlots() && h.getStacks().getStackInSlot(slot).isEmpty()) {
                    h.getStacks().setStackInSlot(slot, s.copy());
                } else {
                    player.getInventory().placeItemBackInInventory(s.copy());
                }
                body.setItem(idx, ItemStack.EMPTY);
            }
        });
    }

    /** Пишет в лог, какие типы слотов Curios есть у игрока (чтобы понять, какой мод что добавил). */
    public static void logSlots(Player player) {
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, ICurioStacksHandler> e : new TreeMap<>(inv.getCurios()).entrySet()) {
                sb.append(e.getKey()).append('(').append(e.getValue().getSlots()).append(") ");
            }
            dev.skinbridge.SkinBridgeMod.LOGGER.info("Curios slot types of {}: {}", player.getName().getString(), sb.toString().trim());
        });
    }
}
