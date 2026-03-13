package base.client.feature.impl.combat;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;

public class Reach extends Module {
    public static BooleanSetting Attack = new BooleanSetting("Attack", "", true, () -> true);
    public static BooleanSetting Interact = new BooleanSetting("Interact", "", false, () -> true);
    public static NumberSetting Attackrange = new NumberSetting("Attack Range", 3.3F, 0.0F, 6.0F, 0.01F, () -> true);
    public static NumberSetting Interactrange = new NumberSetting("Interact Range", 4.5F, 0.0F, 8.0F, 0.01F, () -> true);

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    public Reach() {
        super(
            "Reach",
            "\u0423\u0432\u0435\u043b\u0438\u0447\u0438\u0432\u0430\u0435\u0442 \u0434\u0438\u0441\u0442\u0430\u043d\u0446\u0438\u044e \u0432\u0437\u0430\u0438\u043c\u043e\u0434\u0435\u0439\u0441\u0442\u0432\u0438\u044f/\u0430\u0442\u0430\u043a\u0438",
            Type.Combat
        );
        this.addSettings(new Setting[]{Attack, Attackrange, Interact, Interactrange});
    }

    public static double getattackrange(double currreach) {
        return Client.instance.featureManager.getModuleByClass(Reach.class).getState() && Attack.isEnabled() ? (double)Attackrange.getValue() : currreach;
    }

    public static double getinteractrange(double currreach) {
        return Client.instance.featureManager.getModuleByClass(Reach.class).getState() && Interact.isEnabled() ? (double)Interactrange.getValue() : currreach;
    }
}
