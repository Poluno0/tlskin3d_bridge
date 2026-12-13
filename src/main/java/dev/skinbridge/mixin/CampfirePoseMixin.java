package dev.skinbridge.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Поза "сидит у костра" (Cinematic Interactions), вид от третьего лица:
 * сидит, левая нога вытянута вперёд, правая согнута (колено вверх), правая рука лежит на правом колене,
 * левая лежит на левой ноге. Ноги и сгиб колена рисует сам Cinematic, здесь переписываем корпус и руки.
 */
@Mixin(targets = "net.minecraft.client.model.HumanoidModel", remap = false, priority = 1400)
public abstract class CampfirePoseMixin {

    private static boolean debug() { return dev.skinbridge.CampfireDebug.ON; }
    private static boolean ERR_LOGGED;
    private static boolean LAST_AT;
    private static final String NBT_KEY = "sbrCampfire";
    private static final float CAMPFIRE_MARKER = 0.0123f;
    private static final float LEAN = 0.2f;          // небольшой наклон корпуса назад
    private static final float RIGHT_ARM_X = -0.85f; // правая рука к правому колену
    private static final float LEFT_ARM_X = -0.66f;  // левая рука на левое бедро
    private static final float LEFT_LEG_X = -1.5f;   // левая нога вытянута вперёд

    private static MethodHandle AT_STATION;

    private static boolean atCampfire(LivingEntity e) {
        if (!(e instanceof Player)) return false;
        try {
            if (AT_STATION == null) {
                Class<?> c = Class.forName("dev.dyslexic.cinematic.client.ClientPayloads");
                for (var m : c.getDeclaredMethods()) {
                    // В классе несколько методов atStation; нужен ровно atStation(int), порядок getDeclaredMethods не гарантирован.
                    if (m.getName().equals("atStation") && m.getParameterCount() == 1 && m.getParameterTypes()[0] == int.class && m.getReturnType() != void.class) {
                        m.setAccessible(true);
                        AT_STATION = MethodHandles.lookup().unreflect(m);
                    }
                }
            }
            if (AT_STATION == null) return false;
            Object kind = AT_STATION.invoke(e.getId());
            return kind != null && "CAMPFIRE".equals(((Enum<?>) kind).name());
        } catch (Throwable t) {
            // Раньше здесь обработчик сбрасывался навсегда; теперь одиночная ошибка (вход на сервер, смена мира) не отключает позу до перезапуска игры.
            if (!ERR_LOGGED) {
                ERR_LOGGED = true;
                dev.skinbridge.SkinBridgeMod.LOGGER.warn("[campfire] atStation failed (will retry)", t);
            }
            return false;
        }
    }

    @Inject(method = {"m_6973_", "setupAnim"}, at = @At("RETURN"), require = 0)
    private void sbr$campfirePose(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        boolean at = atCampfire(entity);
        // Метки для ресурспака Fresh Animations (EMF): ForgeData.sbrCampfire и CustomName (читаются через nbt(...))
        try {
            net.minecraft.nbt.CompoundTag pd = entity.getPersistentData();
            if (at) {
                if (!pd.contains(NBT_KEY)) pd.putString(NBT_KEY, "yes");
                if (entity.getCustomName() == null) entity.setCustomName(net.minecraft.network.chat.Component.literal("sbrcampfire"));
            } else {
                if (pd.contains(NBT_KEY)) pd.remove(NBT_KEY);
                if (entity.getCustomName() != null && "sbrcampfire".equals(entity.getCustomName().getString())) entity.setCustomName(null);
            }
        } catch (Throwable ignored) {}
        if (debug() && entity instanceof Player && at != LAST_AT) {
            LAST_AT = at;
            dev.skinbridge.SkinBridgeMod.LOGGER.info("[campfire] entity {} at campfire = {}", entity.getId(), at);
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.player != null) mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("[SBR] campfire=" + at + " (id " + entity.getId() + ")"), true);
            } catch (Throwable ignored) {}
        }
        if (!at) return;
        HumanoidModel<?> self = (HumanoidModel<?>) (Object) this;
        ModelPart head = self.head, body = self.body, rightArm = self.rightArm, leftArm = self.leftArm, leftLeg = self.leftLeg;
        float cos = (float) Math.cos(LEAN), sin = (float) Math.sin(LEAN);
        body.xRot = -LEAN;
        body.y = 12.0f - 12.0f * cos;
        body.z = 12.0f * sin;
        head.y = body.y;
        head.z = body.z;
        float ay = 12.0f - 10.0f * cos, az = 10.0f * sin;
        rightArm.y = ay; rightArm.z = az;
        leftArm.y = ay;  leftArm.z = az;
        rightArm.xRot = RIGHT_ARM_X; rightArm.yRot = 0.0f; rightArm.zRot = 0.0f;
        leftArm.xRot = LEFT_ARM_X;   leftArm.yRot = 0.0f;  leftArm.zRot = 0.0f;
        leftLeg.xRot = LEFT_LEG_X;
        // Маркер для ресурспака Fresh Animations (EMF): varb.campfire = abs(abs(body.rz)-0.0123)<0.0005.
        // 0.0123 рад ~ 0.7 градуса, глазом не заметно.
        body.zRot = CAMPFIRE_MARKER;
    }
}
