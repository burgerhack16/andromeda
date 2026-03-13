package base.client.feature.impl.player;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;

public class Timer extends Module {
    public ModeSetting Mode;
    public ModeSetting LerpDirection;
    public NumberSetting timer;
    public NumberSetting lerpupspeed;
    public NumberSetting lerpdownspeed;
    public NumberSetting lerpmin;
    public NumberSetting lerpmax;
    BooleanSetting InfLerp;
    BooleanSetting BreakLerp;
    BooleanSetting OnlyMove;
    BooleanSetting OnlyHorizontal;
    boolean lerpup = false;
    float lastsetedtimer = 1.0F;
    boolean wasenabled = false;
    boolean nowstable = false;

    public Timer() {
        super(
            "Timer",
            "\u0423\u0432\u0435\u043b\u0438\u0447\u0438\u0432\u0430\u0435\u0442 \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0438\u0433\u0440\u044b",
            Type.Player
        );
        this.Mode = new ModeSetting("Mode", "Stable", () -> true, "Stable", "Lerp");
        this.timer = new NumberSetting("Timer", 2.0F, 0.1F, 10.0F, 0.1F, () -> !this.Mode.getCurrentMode().equals("Lerp"));
        this.LerpDirection = new ModeSetting("LerpDirection", "MinToMax", () -> this.Mode.getCurrentMode().equals("Lerp"), "MinToMax", "MaxToMin");
        this.lerpupspeed = new NumberSetting("Lerp Speed Up", 0.25F, 0.1F, 10.0F, 0.1F, () -> this.Mode.getCurrentMode().equals("Lerp"));
        this.lerpdownspeed = new NumberSetting("Lerp Speed Down", 0.25F, 0.1F, 10.0F, 0.1F, () -> this.Mode.getCurrentMode().equals("Lerp"));
        this.lerpmin = new NumberSetting("LerpMin", 1.0F, 0.1F, 10.0F, 0.1F, () -> this.Mode.getCurrentMode().equals("Lerp"));
        this.lerpmax = new NumberSetting("LerpMax", 5.0F, 0.1F, 10.0F, 0.1F, () -> this.Mode.getCurrentMode().equals("Lerp"));
        this.BreakLerp = new BooleanSetting("BreakLerp", false, () -> this.Mode.getCurrentMode().equals("Lerp"));
        this.InfLerp = new BooleanSetting("InfiniteLerp", false, () -> this.Mode.getCurrentMode().equals("Lerp") && !this.BreakLerp.isEnabled());
        this.OnlyMove = new BooleanSetting("Only Move", false, () -> true);
        this.OnlyHorizontal = new BooleanSetting("Only Horizontal", false, () -> this.OnlyMove.isEnabled());
        this.addSettings(
            new Setting[]{
                this.Mode,
                this.timer,
                this.LerpDirection,
                this.lerpmin,
                this.lerpmax,
                this.lerpupspeed,
                this.lerpdownspeed,
                this.InfLerp,
                this.BreakLerp,
                this.OnlyMove,
                this.OnlyHorizontal
            }
        );
    }

    @EventTarget
    public void onUpdate(EventOnMovePost event) {
        if (this.getState()) {
            this.setSuffix(this.timer.getValue() + "");
            if (this.OnlyMove.isEnabled()) {
                if (this.OnlyHorizontal.isEnabled()) {
                    if (MoveUtil.getspeed2() < 1.0E-6) {
                        this.reenable();
                        return;
                    }
                } else if (MoveUtil.getspeed3() < 1.0E-6) {
                    this.reenable();
                    return;
                }
            }

            this.wasenabled = true;
            String var2 = this.Mode.getCurrentMode();
            switch (var2) {
                case "Stable":
                    TimerUtil.setTimerspeed(this.timer.getValue());
                    break;
                case "Lerp":
                    if (this.nowstable) {
                        return;
                    }

                    if (this.lerpup) {
                        float lerpdiff = this.lerpmax.getValue() - this.lastsetedtimer;
                        if (this.lerpupspeed.getValue() >= lerpdiff) {
                            TimerUtil.setTimerspeed(this.lerpmax.getValue());
                            if (this.BreakLerp.isEnabled()) {
                                this.toggle();
                            }

                            if (this.InfLerp.isEnabled()) {
                                this.lerpup = !this.lerpup;
                            } else {
                                this.nowstable = true;
                            }
                        } else {
                            this.lastsetedtimer = this.lastsetedtimer + this.lerpupspeed.getValue();
                            TimerUtil.setTimerspeed(this.lastsetedtimer);
                        }
                    } else {
                        float lerpdiff = this.lastsetedtimer - this.lerpmin.getValue();
                        if (this.lerpdownspeed.getValue() >= lerpdiff) {
                            TimerUtil.setTimerspeed(this.lerpmin.getValue());
                            if (this.BreakLerp.isEnabled()) {
                                this.toggle();
                            }

                            if (this.InfLerp.isEnabled()) {
                                this.lerpup = !this.lerpup;
                            } else {
                                this.nowstable = true;
                            }
                        } else {
                            this.lastsetedtimer = this.lastsetedtimer - this.lerpdownspeed.getValue();
                            TimerUtil.setTimerspeed(this.lastsetedtimer);
                        }
                    }
            }

            this.lastsetedtimer = TimerUtil.getTimerspeed();
        }
    }

    private void reenable() {
        if (this.wasenabled) {
            TimerUtil.reset();
            this.wasenabled = false;
        }

        this.lastsetedtimer = 1.0F;
        String var1 = this.Mode.getCurrentMode();
        byte var2 = -1;
        switch (var1.hashCode()) {
            case 2364823:
                if (var1.equals("Lerp")) {
                    var2 = 0;
                }
            default:
                switch (var2) {
                    case 0:
                        if (this.LerpDirection.getCurrentMode().equals("MinToMax")) {
                            this.lastsetedtimer = this.lerpmin.getValue();
                        } else {
                            this.lastsetedtimer = this.lerpmax.getValue();
                        }
                    default:
                        this.lerpup = this.LerpDirection.getCurrentMode().equals("MinToMax");
                }
        }
    }

    @Override
    public void onEnable() {
        this.nowstable = false;
        this.lastsetedtimer = 1.0F;
        String var1 = this.Mode.getCurrentMode();
        byte var2 = -1;
        switch (var1.hashCode()) {
            case 2364823:
                if (var1.equals("Lerp")) {
                    var2 = 0;
                }
            default:
                switch (var2) {
                    case 0:
                        if (this.LerpDirection.getCurrentMode().equals("MinToMax")) {
                            this.lastsetedtimer = this.lerpmin.getValue();
                        } else {
                            this.lastsetedtimer = this.lerpmax.getValue();
                        }
                    default:
                        this.lerpup = this.LerpDirection.getCurrentMode().equals("MinToMax");
                        super.onEnable();
                }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        TimerUtil.setTimerspeed(1.0F);
    }
}
