package base.client.feature.impl.visual;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.helpers.utils.TimerUtil;

public class ClientRotations extends Module {
    public static BooleanSetting visualYaw = new BooleanSetting(
        "Visual Yaw",
        "\u041e\u0442\u043e\u0431\u0440\u0430\u0436\u0435\u043d\u0438\u0435 \u0432\u0438\u0437\u0443\u0430\u043b\u044c\u043d\u043e\u0439 \u0440\u043e\u0442\u0430\u0446\u0438\u0438",
        true,
        () -> true
    );
    public static BooleanSetting bodyLockYaw = new BooleanSetting("Body Lock", "YES", false, () -> visualYaw.isEnabled());
    public static BooleanSetting visualPitch = new BooleanSetting(
        "Visual Pitch",
        "\u041e\u0442\u043e\u0431\u0440\u0430\u0436\u0435\u043d\u0438\u0435 \u0432\u0438\u0437\u0443\u0430\u043b\u044c\u043d\u043e\u0439 \u0440\u043e\u0442\u0430\u0446\u0438\u0438",
        true,
        () -> true
    );

    public ClientRotations() {
        super("ClientRotations", "\u0420\u043e\u0442\u0430\u0446\u0438\u044f \u0432\u0438\u0437\u0443\u0430\u043b\u0430\u0439\u0437", Type.Misc);
        this.addSettings(new Setting[]{visualYaw, bodyLockYaw, visualPitch});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }
}
