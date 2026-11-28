package dev.skinbridge;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Лечение «старого скина»: TL Skin Cape хранит скин игрока в своей карте и держит его, пока к нему
 * обращаются (каждое обращение продлевает жизнь на 85 секунд). Если игрок сменил скин и перезашёл, TL
 * отдаёт запомненный старый. Здесь мы при каждом (пере)входе игрока удаляем запись TL, и TL скачивает скин заново.
 * Доступ через рефлексию, т.к. поля у TL закрытые; при любой неудаче только пишем в лог и ничего не ломаем.
 */
public final class TlCacheFixer {
    private static boolean ready;
    private static boolean failed;
    private static Object tlInstance;
    private static Object textureManager;
    private static Field texturesField;
    private static Field preparedField;
    private static Method getSkin;       // ProfileTexture.getSkin()
    private static Method removeByName;  // PreparedProfileManager.removeByName(PlayerName)
    private static java.lang.reflect.Constructor<?> playerNameCtor;

    private TlCacheFixer() {
    }

    private static void init() throws Exception {
        Class<?> tl = Class.forName("org.tlauncher.TLSkinCape");
        Field inst = tl.getDeclaredField("INSTANCE");
        inst.setAccessible(true);
        tlInstance = inst.get(null);
        textureManager = tl.getMethod("getTextureManager").invoke(tlInstance);
        Class<?> tm = textureManager.getClass();
        texturesField = tm.getDeclaredField("textures");
        texturesField.setAccessible(true);
        preparedField = tm.getDeclaredField("preparedProfileManager");
        preparedField.setAccessible(true);
        Class<?> pt = Class.forName("org.tlauncher.model.ProfileTexture");
        getSkin = pt.getMethod("getSkin");
        Class<?> pn = Class.forName("org.tlauncher.model.PlayerName");
        playerNameCtor = pn.getConstructor(GameProfile.class);
        Class<?> ppm = Class.forName("org.tlauncher.util.PreparedProfileManager");
        removeByName = ppm.getMethod("removeByName", pn);
        ready = true;
    }

    /** Забыть всё, что TL знает про этого игрока. Вызывать из основного потока клиента. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void invalidate(GameProfile profile) {
        if (failed || profile == null) {
            return;
        }
        try {
            if (!ready) {
                init();
            }
            Object name = playerNameCtor.newInstance(profile);
            Map textures = (Map) texturesField.get(textureManager);
            Object entry = textures.remove(name);
            if (entry != null) {
                Object skin = getSkin.invoke(entry);
                if (skin instanceof ResourceLocation loc) {
                    Minecraft.getInstance().getTextureManager().release(loc);
                }
            }
            Object prepared = preparedField.get(textureManager);
            if (prepared != null) {
                removeByName.invoke(prepared, name);
            }
            if (entry != null) {
                SkinBridgeMod.LOGGER.info("TL skin cache dropped for {} (player re-joined), skin will be re-downloaded.",
                        profile.getName());
            }
        } catch (Throwable t) {
            failed = true;
            SkinBridgeMod.LOGGER.warn("Could not reset TL Skin Cape cache (stale-skin fix disabled)", t);
        }
    }
}
