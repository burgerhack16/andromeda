package base.client.feature.impl.movement;

import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMove;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;

public class ElytraPlus extends Module {
    public static ModeSetting Mode;
    public static ModeSetting Version;
    public static NumberSetting Factor;

    public ElytraPlus() {
        super(
            "Elytra+",
            "\u041b\u0435\u0442\u0430\u0442\u044c \u043d\u0430 \u044d\u043b\u0438\u0442\u0440\u0430\u0445 \u0431\u044b\u0441\u0442\u0440\u043e",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Grim", () -> true, "Grim");
        Version = new ModeSetting("Version", "1.17+", () -> Mode.getCurrentMode().equals("Grim"), "1.16.5-", "1.17+");
        Factor = new NumberSetting("Factor", 0.9F, 0.001F, 1.0F, 0.001F, () -> Mode.getCurrentMode().equals("Grim"));
        this.addSettings(new Setting[]{Mode, Version, Factor});
    }

    @EventTarget
    @Override
    public void onEnable() {
        super.onEnable();
    }

    @EventTarget
    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void eoj(EventOnJump e) {
    }

    @EventTarget
    public void eom(EventOnMove e) {
    }

    @EventTarget
    public void emi(EventMoveInput e) {
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getmovedir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        String var8 = Mode.getCurrentMode();
        switch (var8) {
            case "Grim":
                if (!mc.player.isGliding() || MoveUtil.getmovedir() == -1.0F) {
                    return;
                } else if (MoveUtil.motYstate() <= 0) {
                    return;
                } else {
                    double d = (double)(Factor.getValue() / 10.0F);
                    double d4 = d * Math.cos(Math.toRadians((double)(mc.player.getYaw() + 90.0F)));
                    double d5 = d * Math.sin(Math.toRadians((double)(mc.player.getYaw() + 90.0F)));
                    EntityUtil.dtp(d4, 0.0, d5);
                    e.setPosX(mc.player.getX());
                    e.setPosY(mc.player.getY());
                    e.setPosZ(mc.player.getZ());
                    if (Version.getCurrentMode().equals("1.16.5-")) {
                        MoveUtil.addmotXZ(d4, d5);
                    }
                }
        }
    }
}
