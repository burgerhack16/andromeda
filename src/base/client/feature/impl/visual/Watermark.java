package base.client.feature.impl.visual;

import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import java.awt.Color;
import java.time.LocalTime;
import net.minecraft.client.gui.DrawContext;

public class Watermark extends Module {
    public Watermark() {
        super("Watermark", "\u0412\u0430\u0442\u0435\u0440\u043c\u0430\u0440\u043a\u0430 \u043a\u043b\u0438\u0435\u043d\u0442\u0430", Type.Visuals);
    }

    @EventTarget
    public void onRenderGui(EventRenderGui e) {
        DrawContext dc = e.dc();
        int x = 2;
        int y = 2;
        String client = "Andromeda";
        String time = LocalTime.now().withNano(0).toString();
        int fps = mc.getCurrentFps();
        String watermarkText = "  | time: [";
        String watermarkText2 = "] | fps: [";
        String watermarkText3 = "] |  ";
        int fontHeight = 9;
        String first = client.substring(0, 1);
        String rest = client.substring(1);
        String fpsStr = String.valueOf(fps);
        int totalWidth = mc.textRenderer.getWidth(first)
            + mc.textRenderer.getWidth(rest)
            + mc.textRenderer.getWidth(watermarkText)
            + mc.textRenderer.getWidth(time)
            + mc.textRenderer.getWidth(watermarkText2)
            + mc.textRenderer.getWidth(fpsStr)
            + mc.textRenderer.getWidth(watermarkText3);
        dc.fill(x - 2, y - 2, x + totalWidth + 2, y + fontHeight + 2, new Color(35, 34, 34, 180).getRGB());
        dc.drawText(mc.textRenderer, first, x, y, new Color(0, 150, 255).getRGB(), false);
        int cx = x + mc.textRenderer.getWidth(first);
        dc.drawText(mc.textRenderer, rest, cx, y, Color.WHITE.getRGB(), false);
        cx += mc.textRenderer.getWidth(rest);
        dc.drawText(mc.textRenderer, watermarkText, cx, y, Color.WHITE.getRGB(), false);
        cx += mc.textRenderer.getWidth(watermarkText);
        dc.drawText(mc.textRenderer, time, cx, y, new Color(0, 150, 255).getRGB(), false);
        cx += mc.textRenderer.getWidth(time);
        dc.drawText(mc.textRenderer, watermarkText2, cx, y, Color.WHITE.getRGB(), false);
        cx += mc.textRenderer.getWidth(watermarkText2);
        dc.drawText(mc.textRenderer, fpsStr, cx, y, new Color(0, 150, 255).getRGB(), false);
        cx += mc.textRenderer.getWidth(fpsStr);
        dc.drawText(mc.textRenderer, watermarkText3, cx, y, Color.WHITE.getRGB(), false);
    }
}
