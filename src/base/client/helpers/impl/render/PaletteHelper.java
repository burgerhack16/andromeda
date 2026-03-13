package base.client.helpers.impl.render;

import base.client.feature.impl.visual.HUD;
import base.client.helpers.Helper;
import java.awt.Color;

public class PaletteHelper implements Helper {
    public PaletteHelper() {
    }

    public static int getHealthColor(float health, float maxHealth) {
        return Color.HSBtoRGB(Math.max(0.0F, Math.min(health, maxHealth) / maxHealth) / 3.0F, 1.0F, 0.8F) | 0xFF000000;
    }

    public static int getColor(Color color) {
        return getColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    public static int getColor(int bright) {
        return getColor(bright, bright, bright, 255);
    }

    public static int getColor(int red, int green, int blue, int alpha) {
        int color = 0;
        color |= alpha << 24;
        color |= red << 16;
        color |= green << 8;
        return color | blue;
    }

    public static int getColor(int brightness, int alpha) {
        return getColor(brightness, brightness, brightness, alpha);
    }

    public static Color rainbow(int delay, float saturation, float brightness) {
        double rainbow = Math.ceil((double)((System.currentTimeMillis() + (long)delay) / 16L));
        rainbow %= 360.0;
        return Color.getHSBColor((float)(rainbow / 360.0), saturation, brightness);
    }

    public static int fadeColor(int startColor, int endColor, float progress) {
        if (progress > 1.0F) {
            progress = 1.0F - progress % 1.0F;
        }

        return fade(startColor, endColor, progress);
    }

    public static int fade(int startColor, int endColor, float progress) {
        float invert = 1.0F - progress;
        int r = (int)((float)(startColor >> 16 & 0xFF) * invert + (float)(endColor >> 16 & 0xFF) * progress);
        int g = (int)((float)(startColor >> 8 & 0xFF) * invert + (float)(endColor >> 8 & 0xFF) * progress);
        int elementCodec = (int)((float)(startColor & 0xFF) * invert + (float)(endColor & 0xFF) * progress);
        int keyCodec = (int)((float)(startColor >> 24 & 0xFF) * invert + (float)(endColor >> 24 & 0xFF) * progress);
        return (keyCodec & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | elementCodec & 0xFF;
    }

    public static Color astolfo(int yOffset) {
        float speed = HUD.time.getValue() * 100.0F;
        float hue = (float)(System.currentTimeMillis() % (long)((int)speed) + (long)yOffset);
        if (hue > speed) {
            hue -= speed;
        }

        hue /= speed;
        if (hue > 0.5F) {
            hue = 0.5F - (hue - 0.5F);
        }

        hue += 0.5F;
        return Color.getHSBColor(hue, 0.4F, 1.0F);
    }
}
