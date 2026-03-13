package base.client.feature.impl.visual.hud.impl;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.impl.visual.hud.HudElement;
import java.awt.Color;
import java.util.Comparator;
import java.util.stream.Collectors;
import net.minecraft.client.util.Window;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class ArrayListElement extends HudElement {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public ArrayListElement() {
        super("ArrayList", "\u041c\u043e\u0434\u0443\u043b\u044c \u043b\u0438\u0441\u0442 \u043c\u043e\u043b");
    }

    @Override
    public void draw(DrawContext dc, double mouseX, double mouseY) {
        Window window = mc.getWindow();
        int screenWidth = window.getScaledWidth();
        int y = 2;
        int padding = 2;
        Color blue = new Color(0, 150, 255);
        Color white = Color.WHITE;

        for (Module module : Client.instance
            .featureManager
            .getModuleList()
            .stream()
            .filter(Module::getState)
            .filter(modulex -> !modulex.isHidden())
            .filter(modulex -> !modulex.getLabel().equalsIgnoreCase("HUD"))
            .sorted(Comparator.<Module>comparingInt(modulex -> mc.textRenderer.getWidth(modulex.getLabel())).reversed())
            .collect(Collectors.toList())) {
            String label = module.getLabel();
            String first = label.substring(0, 1);
            String rest = label.substring(1);
            int textWidth = mc.textRenderer.getWidth(label);
            int x = screenWidth - textWidth - padding;
            dc.drawText(mc.textRenderer, first, x, y, blue.getRGB(), false);
            dc.drawText(mc.textRenderer, rest, x + mc.textRenderer.getWidth(first), y, white.getRGB(), false);
            y += 9 + padding;
        }
    }
}
