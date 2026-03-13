package base.client.feature.impl.player;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;

public class NoSlowBreak extends Module {
    public static BooleanSetting air = new BooleanSetting("In Air", true, () -> true);
    public static BooleanSetting water = new BooleanSetting("In Water", true, () -> true);
    public static BooleanSetting HC = new BooleanSetting("Hotbar Change", true, () -> true);

    public NoSlowBreak() {
        super(
            "NoSlowBreak",
            "\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0443 \u043f\u0440\u0438 \u043b\u043e\u043c\u0430\u043d\u0438\u0438 \u0431\u043b\u043e\u043a\u0430",
            Type.Player
        );
        this.addSettings(new Setting[]{air, water, HC});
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
