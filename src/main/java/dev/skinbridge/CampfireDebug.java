package dev.skinbridge;

/** Переключатель отладки позы у костра (команда /sbrdebug или -Dtlskin3dbridge.debugCampfire=true). */
public final class CampfireDebug {
    public static volatile boolean ON = Boolean.getBoolean("tlskin3dbridge.debugCampfire");
    private CampfireDebug() {}
}
