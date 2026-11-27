package dev.skinbridge;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.tlauncher.TLSkinCape;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Единая точка: «какой скин у этого игрока по версии TL Skin Cape».
 * Используется и для списка игроков / Chat Heads / Simple Voice Chat (через PlayerInfo),
 * и для лежащего тела из LeavingSleeping (по нику).
 */
public final class SkinResolver {
    private static boolean loggedFirstHook;
    private static boolean loggedTlFailure;

    /** Ники, которые мы видели в списке игроков: ник (lower-case) -> профиль. Нужно для вышедших игроков. */
    private static final Map<String, GameProfile> KNOWN = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, GameProfile> eldest) {
            return size() > 512;
        }
    };

    private SkinResolver() {
    }

    /** Скин TL для профиля, либо null, если TL его ещё не загрузил (тогда нужно оставить оригинальный). */
    public static ResourceLocation tlSkin(GameProfile profile) {
        if (profile == null) {
            return null;
        }
        try {
            ResourceLocation loc = TLSkinCape.getLocationSkin(profile);
            if (loc == null || loc.equals(DefaultPlayerSkin.getDefaultSkin())) {
                return null;
            }
            return loc;
        } catch (Throwable t) {
            if (!loggedTlFailure) {
                loggedTlFailure = true;
                SkinBridgeMod.LOGGER.warn("TLSkinCape.getLocationSkin failed, TL skins will not be used in GUI", t);
            }
            return null;
        }
    }

    /** Вызывается из миксина PlayerInfo.getSkinLocation(). */
    public static ResourceLocation forPlayerInfo(PlayerInfo info, ResourceLocation original) {
        ResourceLocation tl = tlSkin(info.getProfile());
        if (tl != null && !loggedFirstHook) {
            loggedFirstHook = true;
            SkinBridgeMod.LOGGER.info("PlayerInfo skin hook is active (first TL skin served for {}).",
                    info.getProfile().getName());
        }
        return tl != null ? tl : original;
    }

    /** Вызывается из миксина LeavingSleeping: скин лежащего игрока по нику. */
    public static ResourceLocation forSleeper(String name, ResourceLocation original) {
        if (name == null || name.isEmpty()) {
            return original;
        }
        GameProfile profile = null;
        ClientPacketListener conn = Minecraft.getInstance().getConnection();
        if (conn != null) {
            PlayerInfo info = conn.getPlayerInfo(name);
            if (info != null) {
                profile = info.getProfile();
            }
        }
        String key = name.toLowerCase(Locale.ROOT);
        if (profile == null) {
            profile = KNOWN.get(key);
        }
        if (profile == null) {
            // Игрока не было в сети, пока мы были в мире: просим TL найти скин по нику.
            profile = new GameProfile(null, name);
            KNOWN.put(key, profile);
        }
        ResourceLocation tl = tlSkin(profile);
        return tl != null ? tl : original;
    }

    public static void remember(PlayerInfo info) {
        GameProfile p = info.getProfile();
        if (p != null && p.getName() != null && p.getId() != null) {
            KNOWN.put(p.getName().toLowerCase(Locale.ROOT), p);
        }
    }
}
