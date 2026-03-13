package base.client.helpers.utils;

import base.client.Client;
import base.client.feature.impl.combat.Criticals;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.client.MinecraftClient;

public class CombatUtil {
    public static float ofallDistance = 0.0F;
    public static float fallDistance = 0.0F;
    static MinecraftClient mc = MinecraftClient.getInstance();

    public CombatUtil() {
    }

    public static boolean canCrit(boolean skipblind) {
        return canCrit(skipblind, false);
    }

    public static boolean canCrit(boolean skipblind, boolean skipsprint) {
        return Client.instance.featureManager.getModuleByClass(Criticals.class).getState()
            ? Criticals.canCrit()
            : (double)fallDistance > 0.01
                && !mc.player.isOnGround()
                && !Client.instance.packet.LastGround
                && !mc.player.isClimbing()
                && (!mc.player.hasStatusEffect(StatusEffects.BLINDNESS) || skipblind)
                && !mc.player.isTouchingWater()
                && !mc.player.hasPassengers()
                && (!mc.player.isSprinting() || skipsprint);
    }

    public static boolean canCrit() {
        return canCrit(false, false);
    }

    public static boolean passcooldown() {
        return mc.player.getAttackCooldownProgress(0.5F) >= 1.0F;
    }

    public static void resetfd() {
        ofallDistance = 0.0F;
        fallDistance = 0.0F;
    }

    public static void resetfd(float val) {
        ofallDistance = val;
        fallDistance = val;
    }
}
