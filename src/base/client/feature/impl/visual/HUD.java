package base.client.feature.impl.visual;

import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.visual.hud.HudElement;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ColorSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import java.awt.Color;

public class HUD extends Module {
    public static ModeSetting colorList = new ModeSetting(
        "Global Color", "Astolfo", () -> true, "Astolfo", "Static", "Fade", "Rainbow", "Custom", "None", "Category"
    );
    public static NumberSetting time = new NumberSetting("Color Time", 30.0F, 1.0F, 100.0F, 1.0F, () -> true);
    public static ColorSetting onecolor = new ColorSetting(
        "One Color",
        new Color(16777215).getRGB(),
        () -> colorList.currentMode.equals("Fade") || colorList.currentMode.equals("Custom") || colorList.currentMode.equals("Static")
    );
    public static ColorSetting twocolor = new ColorSetting("Two Color", new Color(16711680).getRGB(), () -> colorList.currentMode.equals("Custom"));

    public HUD() {
        super("HUD", "\u041e\u0442\u043e\u0431\u0440\u0430\u0436\u0430\u0435\u0442 \u0445\u0443\u0434 \u0447\u0438\u0442\u0430", Type.Visuals);
        this.addSettings(new Setting[]{colorList, time, onecolor, twocolor});
    }

    @Override
    public void onEnable() {
        HudElement.initElements();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        HudElement.getElements().clear();
        super.onDisable();
    }

    @EventTarget
    public void onRenderGui(EventRenderGui e) {
        for (HudElement hudElement : HudElement.getElements()) {
            hudElement.draw(e.dc(), mc.mouse.getX(), mc.mouse.getY());
        }
    }
}
