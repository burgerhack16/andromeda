package base.client.helpers.impl.render;

import net.minecraft.client.MinecraftClient;

public class AnimationHelper {
    public AnimationHelper() {
    }

    public static float animation(float animation, float target, float speedTarget) {
        float dif = (target - animation) / Math.max((float)MinecraftClient.getInstance().getCurrentFps(), 5.0F) * 15.0F;
        if (dif > 0.0F) {
            dif = Math.max(speedTarget, dif);
            dif = Math.min(target - animation, dif);
        } else if (dif < 0.0F) {
            dif = Math.min(-speedTarget, dif);
            dif = Math.max(target - animation, dif);
        }

        return animation + dif;
    }

    public static float calculateCompensation(float target, float current, long delta, double speed) {
        float diff = current - target;
        if (delta < 1L) {
            delta = 1L;
        }

        if (delta > 1000L) {
            delta = 16L;
        }

        double dif = Math.max(speed * (double)delta / 16.666666F, 0.5);
        if ((double)diff > speed) {
            current = (float)((double)current - dif);
            if (current < target) {
                current = target;
            }
        } else if ((double)diff < -speed) {
            current = (float)((double)current + dif);
            if (current > target) {
                current = target;
            }
        } else {
            current = target;
        }

        return current;
    }
}
