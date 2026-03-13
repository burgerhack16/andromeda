package base.client.feature.impl.visual;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ColorSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import java.awt.Color;
import java.util.List;

public class ModuleList extends Module {
    public static ModeSetting sortMode;
    public static ModeSetting fontRenderType;
    public static ModeSetting borderMode;
    public static BooleanSetting backGround;
    public static BooleanSetting backGroundGradient = new BooleanSetting("BackGround Gradient", false, () -> backGround.isEnabled());
    public static ColorSetting backGroundColor2 = new ColorSetting(
        "BackGround Color Two", Color.BLACK.getRGB(), () -> backGround.isEnabled() && backGroundGradient.isEnabled()
    );
    public static ColorSetting backGroundColor = new ColorSetting("BackGround Color", Color.BLACK.getRGB(), () -> backGround.isEnabled());
    public static BooleanSetting border;
    public static BooleanSetting rightBorder;
    public static NumberSetting x;
    public static NumberSetting y;
    public static NumberSetting offset;
    public static NumberSetting size;
    public static NumberSetting borderWidth;
    public static NumberSetting rainbowSaturation;
    public static NumberSetting rainbowBright;
    public static NumberSetting fontX;
    public static NumberSetting fontY;
    public static BooleanSetting blur = new BooleanSetting("Blur", false, () -> backGround.isEnabled());
    public static BooleanSetting suffix;
    public static ModeSetting colorSuffixMode = new ModeSetting(
        "Suffix Mode Color", "Default", () -> suffix.isEnabled(), "Astolfo", "Default", "Static", "Rainbow", "Custom", "Category"
    );
    public static ColorSetting suffixColor = new ColorSetting(
        "Suffix Color",
        Color.GRAY.getRGB(),
        () -> colorSuffixMode.currentMode.equals("Custom") || colorSuffixMode.currentMode.equals("Static") && suffix.isEnabled()
    );
    public static ModeSetting position = new ModeSetting("Position", "Right", () -> true, "Right", "Left");

    public ModuleList() {
        super(
            "ModuleList",
            "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u0441\u043f\u0438\u0441\u043e\u043a \u0432\u0441\u0435\u0445 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u043d\u044b\u0445 \u043c\u043e\u0434\u0443\u043b\u0435\u0439",
            Type.Visuals
        );
        borderMode = new ModeSetting("Border Mode", "Full", () -> border.isEnabled(), "Full", "Single");
        sortMode = new ModeSetting("FeatureList Sort", "Length", () -> true, "Length", "Alphabetical");
        fontRenderType = new ModeSetting("FontRender Type", "Shadow", () -> true, "Default", "Shadow", "Outline");
        backGround = new BooleanSetting("Background", true, () -> true);
        border = new BooleanSetting("Border", true, () -> true);
        rightBorder = new BooleanSetting("Right Border", true, () -> true);
        suffix = new BooleanSetting("Suffix", true, () -> true);
        rainbowSaturation = new NumberSetting(
            "Rainbow Saturation", 0.8F, 0.1F, 1.0F, 0.1F, () -> HUD.colorList.currentMode.equals("Rainbow") || colorSuffixMode.currentMode.equals("Rainbow")
        );
        rainbowBright = new NumberSetting(
            "Rainbow Brightness", 1.0F, 0.1F, 1.0F, 0.1F, () -> HUD.colorList.currentMode.equals("Rainbow") || colorSuffixMode.currentMode.equals("Rainbow")
        );
        fontX = new NumberSetting("FontX", 0.0F, -4.0F, 20.0F, 0.1F, () -> true);
        fontY = new NumberSetting("FontY", 0.0F, -4.0F, 20.0F, 0.01F, () -> true);
        x = new NumberSetting("FeatureList X", 0.0F, 0.0F, 500.0F, 1.0F, () -> !blur.isEnabled());
        y = new NumberSetting("FeatureList Y", 0.0F, 0.0F, 500.0F, 1.0F, () -> !blur.isEnabled());
        size = new NumberSetting("Size", 0.25F, 1.0F, 4.0F, 0.01F, () -> true);
        offset = new NumberSetting("Font Offset", 11.0F, 7.0F, 20.0F, 0.5F, () -> true);
        borderWidth = new NumberSetting("Border Width", 1.0F, 0.0F, 10.0F, 0.1F, () -> rightBorder.isEnabled());
        this.addSettings(
            new Setting[]{
                position,
                sortMode,
                fontRenderType,
                borderMode,
                colorSuffixMode,
                suffixColor,
                fontX,
                fontY,
                border,
                rightBorder,
                suffix,
                borderWidth,
                backGround,
                backGroundGradient,
                backGroundColor,
                backGroundColor2,
                rainbowSaturation,
                rainbowBright,
                x,
                y,
                offset
            }
        );
    }

    private static Module getNextEnabledFeature(List<Module> features, int index) {
        for (int i = index; i < features.size(); i++) {
            Module feature = features.get(i);
            if (feature.getState() && feature.isVisible() && !feature.getSuffix().equals("ClickGui") && feature.isVisible()) {
                return feature;
            }
        }

        return null;
    }

    boolean isSuffixEnabled(Module m) {
        return suffix.isEnabled() && m.isSuffixVisible();
    }
}
