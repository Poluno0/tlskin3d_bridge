package dev.skinbridge.sleeping;

import com.mojang.authlib.GameProfile;
import dev.skinbridge.SkinBridgeMod;
import dev.skinbridge.SkinResolver;
import net.mcreator.sleepingforce.world.inventory.InventMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Хранит «призрачную» модель владельца тела для окна осмотра. */
public final class GhostCache {
    private static GhostPlayer ghost;
    private static ClientLevel ghostLevel;
    private static GameProfile ghostProfile;
    private static boolean logged;

    private GhostCache() {
    }

    /** Вместо модели смотрящего игрока вернуть модель владельца тела (если удалось определить). */
    public static Entity forScreen(Entity fallback) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || !(mc.screen instanceof AbstractContainerScreen<?> screen)
                    || !(screen.getMenu() instanceof InventMenu menu)) {
                return fallback;
            }
            BlockEntity be = mc.level.getBlockEntity(new BlockPos(menu.x, menu.y, menu.z));
            if (be == null) {
                return fallback;
            }
            CompoundTag data = be.getPersistentData();
            GameProfile profile = SkinResolver.profileFor(data.getString("name"), data.getString(ExtraSlots.TAG_UUID));
            if (profile == null) {
                return fallback;
            }
            if (ghost == null || ghostLevel != mc.level || !profile.equals(ghostProfile)) {
                ghost = new GhostPlayer(mc.level, profile);
                ghostLevel = mc.level;
                ghostProfile = profile;
                if (!logged) {
                    logged = true;
                    SkinBridgeMod.LOGGER.info("Sleeping body GUI now shows the owner's model ({}).", profile.getName());
                }
            }
            if (be instanceof Container c) {
                ghost.setItemSlot(EquipmentSlot.HEAD, c.getItem(39));
                ghost.setItemSlot(EquipmentSlot.CHEST, c.getItem(38));
                ghost.setItemSlot(EquipmentSlot.LEGS, c.getItem(37));
                ghost.setItemSlot(EquipmentSlot.FEET, c.getItem(36));
                ghost.setItemSlot(EquipmentSlot.OFFHAND, c.getItem(ExtraSlots.OFFHAND));
            }
            return ghost;
        } catch (Throwable t) {
            if (!logged) {
                logged = true;
                SkinBridgeMod.LOGGER.warn("Could not build the owner's model for the body GUI", t);
            }
            return fallback;
        }
    }
}
