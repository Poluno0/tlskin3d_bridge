package dev.skinbridge.sleeping;

import com.mojang.authlib.GameProfile;
import dev.skinbridge.SkinResolver;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.tlauncher.TLSkinCape;

/** Модель владельца тела для окна осмотра: в мире не существует, только рисуется в интерфейсе. */
public class GhostPlayer extends RemotePlayer {
    public GhostPlayer(ClientLevel level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public ResourceLocation getSkinTextureLocation() {
        ResourceLocation tl = SkinResolver.tlSkin(getGameProfile());
        return tl != null ? tl : DefaultPlayerSkin.getDefaultSkin(getUUID());
    }

    @Override
    public String getModelName() {
        try {
            return TLSkinCape.getSkinType(getGameProfile());
        } catch (Throwable t) {
            return "default";
        }
    }

    @Override
    public boolean isModelPartShown(PlayerModelPart part) {
        return true;
    }
}
