package base.client.helpers.impl.render;

import org.lwjgl.opengl.GL11;

public class RenderHelper {
    public RenderHelper() {
    }

    public static int darker(int color, float factor) {
        int r = (int)((float)(color >> 16 & 0xFF) * factor);
        int g = (int)((float)(color >> 8 & 0xFF) * factor);
        int elementCodec = (int)((float)(color & 0xFF) * factor);
        int keyCodec = color >> 24 & 0xFF;
        return (r & 0xFF) << 16 | (g & 0xFF) << 8 | elementCodec & 0xFF | (keyCodec & 0xFF) << 24;
    }

    public static void setColor(int color) {
        GL11.glColor4ub((byte)(color >> 16 & 0xFF), (byte)(color >> 8 & 0xFF), (byte)(color & 0xFF), (byte)(color >> 24 & 0xFF));
    }
}
