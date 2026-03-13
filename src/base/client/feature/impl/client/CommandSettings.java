package base.client.feature.impl.client;

import base.client.feature.impl.LockedModule;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;

public class CommandSettings extends LockedModule {
    public static BooleanSetting FullCheck = new BooleanSetting(
        "FullCheck",
        "\u041f\u043e\u043a\u0430\u0436\u0435\u0442 \u0432\u0441\u044e \u0438\u043d\u0444\u0443 \u0432 .check \u0438\u0433\u043d\u043e\u0440\u0438\u0440\u0443\u044f \u0432\u0438\u0434\u0438\u043c\u043e\u0441\u0442\u044c",
        false,
        () -> true
    );

    public CommandSettings() {
        super("CommandSettings", "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u043a\u043e\u043c\u0430\u043d\u0434", Type.Client);
        this.addSettings(new Setting[]{FullCheck});
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }
}
