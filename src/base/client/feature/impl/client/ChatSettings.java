package base.client.feature.impl.client;

import base.client.feature.impl.LockedModule;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;

public class ChatSettings extends LockedModule {
    public static ModeSetting CommandBrackets = new ModeSetting("CommandBrackets", "[]", () -> true, "<>", "{}", "[]");
    public static ModeSetting ClientNameColor = new ModeSetting(
        "ClientNameColor", "Blue", () -> true, "Blue", "DarkBlue", "Red", "DarkRed", "Green", "DarkGreen", "Yellow", "Gray", "DarkGray"
    );

    public ChatSettings() {
        super(
            "ChatSettings",
            "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0432\u043d\u0443\u0442\u0440\u0435\u043d\u043d\u0438\u0445 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0439(\u044d\u0442\u043e\u0442 \u043c\u043e\u0434\u0443\u043b\u044c \u043d\u0435 \u043e\u0431\u044f\u0437\u0430\u0442\u0435\u043b\u044c\u043d\u043e \u0432\u043a\u043b\u044e\u0447\u0430\u0442\u044c)",
            Type.Client
        );
        this.addSettings(new Setting[]{CommandBrackets, ClientNameColor});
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
