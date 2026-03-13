package base.client.feature.impl.visual;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class Ambience extends Module {
    private final NumberSetting spinspeed;
    private final NumberSetting customtime;
    private final ModeSetting tmode;
    private final ModeSetting wmode;
    private long spin = 0L;

    public Ambience() {
        super(
            "Ambience",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u043c\u0435\u043d\u044f\u0442\u044c \u043f\u043e\u0433\u043e\u0434\u0443",
            Type.Visuals
        );
        this.tmode = new ModeSetting("Time Mode", "Spin", () -> true, "Day", "Night", "Morning", "Sunset", "Spin", "Custom", "None");
        this.wmode = new ModeSetting("Weather Mode", "Sun", () -> true, "Sun", "Rain", "Thunder", "None");
        this.spinspeed = new NumberSetting("Spin Speed", 2.0F, -10.0F, 10.0F, 1.0F, () -> this.tmode.getCurrentMode().equals("Spin"));
        this.customtime = new NumberSetting("Custom Time", 1200.0F, 0.0F, 12000.0F, 1000.0F, () -> this.tmode.getCurrentMode().equals("Custom"));
        this.addSettings(new Setting[]{this.tmode, this.spinspeed, this.customtime, this.wmode});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            event.setCancelled(true);
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        String md = this.tmode.getCurrentMode();
        String wm = this.wmode.getCurrentMode();
        this.setSuffix(md);
        switch (md) {
            case "Spin":
                mc.world.getLevelProperties().setTimeOfDay(this.spin);
                this.spin = (long)((float)this.spin + this.spinspeed.getValue() * 100.0F);
                break;
            case "Day":
                mc.world.getLevelProperties().setTimeOfDay(5000L);
                break;
            case "Night":
                mc.world.getLevelProperties().setTimeOfDay(17000L);
                break;
            case "Morning":
                mc.world.getLevelProperties().setTimeOfDay(0L);
                break;
            case "Sunset":
                mc.world.getLevelProperties().setTimeOfDay(13000L);
                break;
            case "Custom":
                mc.world.getLevelProperties().setTimeOfDay((long)this.customtime.getValue());
        }

        switch (wm) {
            case "Sun":
                mc.world.setRainGradient(0.0F);
                mc.world.setThunderGradient(0.0F);
                break;
            case "Rain":
                mc.world.setRainGradient(1.0F);
                mc.world.setThunderGradient(0.0F);
                break;
            case "Thunder":
                mc.world.setRainGradient(1.0F);
                mc.world.setThunderGradient(1.0F);
        }
    }
}
