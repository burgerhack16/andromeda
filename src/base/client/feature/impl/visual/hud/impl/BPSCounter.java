package base.client.feature.impl.visual.hud.impl;

import base.client.feature.impl.visual.hud.HudElement;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class BPSCounter extends HudElement {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public BPSCounter() {
        super(
            "BPSCounter",
            "\u041e\u0442\u043e\u0431\u0440\u0436\u0430\u0435\u0442 \u0442\u0432\u043e\u044e \u0441\u043a\u043e\u0440\u0441\u0442\u044c \u0432 \u0431/\u0441"
        );
        this.position.set(100.0F, 100.0F);
        this.size.set(0.0F, 9.0F);
    }

    @Override
    public void draw(DrawContext dc, double mouseX, double mouseY) {
        super.draw(dc, mouseX, mouseY);
        double dx = mc.player.getX() - mc.player.lastRenderX;
        double dy = mc.player.getY() - mc.player.lastRenderY;
        double dz = mc.player.getZ() - mc.player.lastRenderZ;
        double speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
        speed = (double)Math.round(speed / 0.1) * 0.1;
        this.size.set((float)mc.textRenderer.getWidth(speed + ""), this.size.y);
        dc.drawText(mc.textRenderer, speed + "", 100, 100, Color.BLACK.getRGB(), false);
    }
}
