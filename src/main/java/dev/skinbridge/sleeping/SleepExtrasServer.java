package dev.skinbridge.sleeping;

import dev.skinbridge.SkinBridgeMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Серверная часть: при выходе игрока прячем в тело вторую руку, аксессуары Curios и UUID,
 * при входе возвращаем. Обработчик выхода идёт ПОСЛЕ обработчика LeavingSleeping (создаёт тело),
 * обработчик входа идёт ДО него (он удаляет тело).
 */
@Mod.EventBusSubscriber(modid = SkinBridgeMod.MOD_ID)
public final class SleepExtrasServer {
    private SleepExtrasServer() {
    }

    private static boolean curiosLoaded() {
        return ModList.get().isLoaded("curios");
    }

    private static BlockEntity findBody(Player p) {
        Level level = p.level();
        BlockPos pos = BlockPos.containing(p.getX(), p.getY(), p.getZ());
        Block sleepBlock = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("sleeping_force", "sleep_player"));
        BlockState state = level.getBlockState(pos);
        if (sleepBlock == null || state.getBlock() != sleepBlock) {
            return null;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof Container)) {
            return null;
        }
        if (!be.getPersistentData().getString("name").equals(p.getName().getString())) {
            return null;
        }
        return be;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) {
            return;
        }
        try {
            BlockEntity be = findBody(p);
            if (be == null) {
                return;
            }
            Container body = (Container) be;
            be.getPersistentData().putString(ExtraSlots.TAG_UUID, p.getStringUUID());

            ItemStack off = p.getInventory().offhand.get(0);
            if (!off.isEmpty()) {
                body.setItem(ExtraSlots.OFFHAND, off.copy());
                p.getInventory().offhand.set(0, ItemStack.EMPTY);
            }
            ListTag curios = new ListTag();
            if (curiosLoaded()) {
                curios = CuriosCompat.take(p, body);
            }
            be.getPersistentData().put(ExtraSlots.TAG_CURIOS, curios);

            be.setChanged();
            BlockState st = be.getBlockState();
            p.level().sendBlockUpdated(be.getBlockPos(), st, st, 3);
        } catch (Throwable t) {
            SkinBridgeMod.LOGGER.error("Failed to store extra items into sleeping body for {}", p.getName().getString(), t);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) {
            return;
        }
        try {
            BlockEntity be = findBody(p);
            if (be == null) {
                return;
            }
            Container body = (Container) be;

            ItemStack off = body.getItem(ExtraSlots.OFFHAND);
            if (!off.isEmpty()) {
                if (p.getInventory().offhand.get(0).isEmpty()) {
                    p.getInventory().offhand.set(0, off.copy());
                } else {
                    p.getInventory().placeItemBackInInventory(off.copy());
                }
                body.setItem(ExtraSlots.OFFHAND, ItemStack.EMPTY);
            }

            ListTag list = be.getPersistentData().getList(ExtraSlots.TAG_CURIOS, 10);
            if (!list.isEmpty()) {
                if (curiosLoaded()) {
                    CuriosCompat.give(p, body, list);
                }
                // Если Curios убрали из сборки или что-то не влезло, всё оставшееся отдаём в инвентарь.
                for (int i = ExtraSlots.CURIOS_FIRST; i < ExtraSlots.TOTAL; i++) {
                    ItemStack s = body.getItem(i);
                    if (!s.isEmpty()) {
                        p.getInventory().placeItemBackInInventory(s.copy());
                        body.setItem(i, ItemStack.EMPTY);
                    }
                }
            }
            be.getPersistentData().remove(ExtraSlots.TAG_CURIOS);
            be.setChanged();
        } catch (Throwable t) {
            SkinBridgeMod.LOGGER.error("Failed to restore extra items from sleeping body for {}", p.getName().getString(), t);
        }
    }
}
