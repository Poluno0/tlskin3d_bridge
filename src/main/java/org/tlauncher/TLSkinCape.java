package org.tlauncher;

import com.mojang.authlib.GameProfile;
import net.minecraft.resources.ResourceLocation;

/** Заглушка ТОЛЬКО для компиляции. В готовый jar не попадает (см. exclude в build.gradle). */
public class TLSkinCape {
    public static ResourceLocation getLocationSkin(GameProfile profile) {
        throw new UnsupportedOperationException("stub");
    }

    public static String getSkinType(GameProfile profile) {
        throw new UnsupportedOperationException("stub");
    }
}
