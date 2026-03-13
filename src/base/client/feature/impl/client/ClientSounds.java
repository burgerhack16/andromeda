package base.client.feature.impl.client;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;

public class ClientSounds extends Module {
    public static ModeSetting Mode = new ModeSetting(
        "Mode",
        "Bubble",
        () -> true,
        "Bubble",
        "Break",
        "Piano",
        "Augustus",
        "Sigma",
        "Heavy",
        "Discord",
        "Airpods",
        "Akrien",
        "Alarm",
        "Baloon",
        "BaloonFast",
        "Basic",
        "Vega",
        "Frontiers",
        "Nursultan",
        "Ori",
        "Ori2",
        "Speech",
        "SpeechEcho",
        "Sweep",
        "Tone",
        "Vl",
        "Wood",
        "Mouse",
        "Execution"
    );

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    public ClientSounds() {
        super(
            "ClientSounds",
            "\u0417\u0432\u0443\u043a\u0438 \u043f\u0440\u0438 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0438 \u0444\u0443\u043d\u043a\u0446\u0438\u0438 \u0438 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0438",
            Type.Client
        );
        this.addSettings(new Setting[]{Mode});
    }
}
