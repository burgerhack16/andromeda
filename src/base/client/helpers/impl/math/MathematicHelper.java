package base.client.helpers.impl.math;

import base.client.helpers.Helper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public class MathematicHelper implements Helper {
    public MathematicHelper() {
    }

    public static float wrapDegrees(float value) {
        value %= 360.0F;
        if (value >= 180.0F) {
            value -= 360.0F;
        }

        if (value < -180.0F) {
            value += 360.0F;
        }

        return value;
    }

    public static double wrapDegrees(double value) {
        value %= 360.0;
        if (value >= 180.0) {
            value -= 360.0;
        }

        if (value < -180.0) {
            value += 360.0;
        }

        return value;
    }

    public static BigDecimal round(float f, int times) {
        BigDecimal bd = new BigDecimal(Float.toString(f));
        return bd.setScale(times, RoundingMode.HALF_UP);
    }

    public static int getMiddle(int old, int newValue) {
        return (old + newValue) / 2;
    }

    public static double round(double num, double increment) {
        double v = (double)Math.round(num / increment) * increment;
        BigDecimal bd = new BigDecimal(v);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public static float round(float num, float increment) {
        float v = (float)Math.round(num / increment) * increment;
        BigDecimal bd = new BigDecimal((double)v);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.floatValue();
    }

    public static float checkAngle(float one, float two, float three) {
        float f = MathHelper.wrapDegrees(one - two);
        if (f < -three) {
            f = -three;
        }

        if (f >= three) {
            f = three;
        }

        return one - f;
    }

    public static double getVecDist(Vec3d vec1, Vec3d vec2) {
        double x = vec1.x - vec2.x;
        double y = vec1.y - vec2.y;
        double z = vec1.z - vec2.z;
        return Math.sqrt((double)((float)(x * x + y * y + z * z)));
    }

    public static float randomizeFloat(float min, float max) {
        return (float)((double)min + (double)(max - min) * Math.random());
    }
}
