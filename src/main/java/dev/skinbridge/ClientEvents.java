package dev.skinbridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Раз в полсекунды сверяет список игроков. Если у UUID появился НОВЫЙ объект PlayerInfo
 * (игрок зашёл или перезашёл), сбрасываем кэш TL для него, чтобы подтянулся актуальный скин.
 */
@Mod.EventBusSubscriber(modid = SkinBridgeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private static final Map<UUID, PlayerInfo> SEEN = new HashMap<>();
    private static ClientPacketListener lastConn;
    private static int counter;
    private static boolean curiosLogged;

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onCommands(net.minecraftforge.client.event.RegisterClientCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("sbrdebug").executes(ctx -> {
            dev.skinbridge.CampfireDebug.ON = !dev.skinbridge.CampfireDebug.ON;
            ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("[SBR] campfire debug = " + dev.skinbridge.CampfireDebug.ON), false);
            return 1;
        }));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++counter % 10 != 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener conn = mc.getConnection();
        if (conn == null) {
            SEEN.clear();
            lastConn = null;
            return;
        }
        if (conn != lastConn) { // новое подключение к миру/серверу
            SEEN.clear();
            lastConn = conn;
        }
        if (!curiosLogged && mc.player != null && net.minecraftforge.fml.ModList.get().isLoaded("curios")) {
            curiosLogged = true;
            try {
                dev.skinbridge.sleeping.CuriosCompat.logSlots(mc.player);
            } catch (Throwable t) {
                SkinBridgeMod.LOGGER.warn("Could not list Curios slots", t);
            }
        }
        UUID self = mc.player != null ? mc.player.getUUID() : null;
        Map<UUID, PlayerInfo> now = new HashMap<>();
        for (PlayerInfo info : conn.getOnlinePlayers()) {
            UUID id = info.getProfile().getId();
            if (id == null) {
                continue;
            }
            now.put(id, info);
            SkinResolver.remember(info);
            PlayerInfo before = SEEN.get(id);
            if (before != info && !id.equals(self)) {
                TlCacheFixer.invalidate(info.getProfile());
            }
        }
        SEEN.clear();
        SEEN.putAll(now);
    }
}
