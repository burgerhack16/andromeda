package base.client.feature.impl.visual;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.NumberSetting;

public class PersonViewer extends Module {
    public static NumberSetting viewerYaw;
    public static NumberSetting fovModifier;
    public static NumberSetting viewerPitch;

    public PersonViewer() {
        super(
            "PersonViewer",
            "\u041f\u043e\u0432\u043e\u0437\u044f\u043b\u044f\u0435\u0442 \u0438\u0437\u043c\u0435\u043d\u044f\u0442\u044c \u043f\u043e\u043b\u043e\u0436\u0435\u043d\u0438\u0435 \u043a\u0430\u043c\u0435\u0440\u044b \u0432\u0442\u043e\u0440\u043e\u0433\u043e \u0438 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430",
            Type.Visuals
        );
        fovModifier = new NumberSetting("Distance", 4.0F, 1.0F, 50.0F, 1.0F, () -> true);
        viewerYaw = new NumberSetting("Yaw", 10.0F, -50.0F, 50.0F, 5.0F, () -> true);
        viewerPitch = new NumberSetting("Pitch", 10.0F, -50.0F, 50.0F, 5.0F, () -> true);
        this.addSettings(new Setting[]{fovModifier, viewerYaw, viewerPitch});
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
