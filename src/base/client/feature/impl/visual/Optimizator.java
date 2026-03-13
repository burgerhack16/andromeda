package base.client.feature.impl.visual;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;

public class Optimizator extends Module {
    public static BooleanSetting GlowCancel = new BooleanSetting("Glow Cancel", true, () -> true);

    public Optimizator() {
        super("Optimizator", "\u041e\u043f\u0442\u0438\u043c\u0438\u0437\u0430\u0446\u0438\u044f", Type.Misc);
        this.addSettings(new Setting[]{GlowCancel});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }
}
