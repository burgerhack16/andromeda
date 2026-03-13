package base.client.helpers.utils;

import java.awt.Color;

public class ColorUtil {
    public ColorUtil() {
    }

    public static int getRainbow(float seconds, float saturation, float brightness) {
        float hue = (float)(System.currentTimeMillis() % (long)((int)(seconds * 1000.0F))) / (seconds * 1000.0F);
        return Color.HSBtoRGB(hue, saturation, brightness);
    }

    public static int getRainbow(float seconds, float saturation, float brightness, long index) {
        float hue = (float)((System.currentTimeMillis() + index) % (long)((int)(seconds * 1000.0F))) / (seconds * 1000.0F);
        return Color.HSBtoRGB(hue, saturation, brightness);
    }
}
