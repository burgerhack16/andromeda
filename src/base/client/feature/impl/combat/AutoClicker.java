package base.client.feature.impl.combat;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventRunGameLoop;
import base.client.event.events.impl.game.EventTick;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.math.MathematicHelper;
import base.client.helpers.utils.TimerHelper;

public class AutoClicker extends Module {
    public TimerHelper lastattacktimer = new TimerHelper();
    int index = 0;
    int index1 = 0;
    int index2 = 0;
    int index3 = 0;
    long lastms1 = System.currentTimeMillis();
    long lastms = System.currentTimeMillis();
    int completeclicks = 0;
    float nextcps = 0.0F;
    boolean cpsup = false;
    ModeSetting CPSMode = new ModeSetting("CPS Mode", "Random", () -> true, "Random", "Smooth", "UpDown");
    NumberSetting MaxClicksPerTick = new NumberSetting("Max Clicks Per Tick", 2.0F, 1.0F, 20.0F, 1.0F, () -> true);
    NumberSetting CpsMin = new NumberSetting("Min Cps", 12.0F, 1.0F, 40.0F, 1.0F, () -> true);
    NumberSetting CpsMax = new NumberSetting("Max Cps", 15.0F, 1.0F, 40.0F, 1.0F, () -> true);
    BooleanSetting DoubleClicking = new BooleanSetting("DoubleClicking", false, () -> true);
    NumberSetting DoubleClickChance = new NumberSetting(
        "DoubleClick Chance", 60.0F, 0.0F, 100.0F, 1.0F, () -> this.DoubleClicking.isVisible() && this.DoubleClicking.isEnabled()
    );

    public AutoClicker() {
        super(
            "AutoClicker",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u043a\u043b\u0438\u043a\u0430\u0435\u0442 \u0432\u043c\u0435\u0441\u0442\u043e \u0432\u0430\u0441",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.CPSMode, this.MaxClicksPerTick, this.CpsMin, this.CpsMax, this.DoubleClicking, this.DoubleClickChance});
    }

    @Override
    public void onEnable() {
        this.index1 = 0;
        this.index2 = 0;
        this.completeclicks = 0;
        this.nextcps = 0.0F;
        this.cpsup = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onTick(EventTick e) {
        int currcps = 0;
        currcps = (int)Math.min((float)this.completeclicks, this.MaxClicksPerTick.getValue());
        this.completeclicks -= currcps;
        if (usingautoclicker()) {
            this.nextcps = this.CpsMin.getValue();
        }

        while (currcps > 0) {
            currcps--;
            mc.doAttack();
            mc.attackCooldown = 0;
        }

        this.completeclicks = (int)Math.min((float)this.completeclicks, this.MaxClicksPerTick.getValue());
    }

    @EventTarget
    public void oRGL(EventRunGameLoop event) {
        if (!usingautoclicker()) {
            this.completeclicks = Math.min(this.completeclicks, 1);
        } else if (this.lastattacktimer.hasTimeElapsed((long)(1000.0 / (double)this.nextcps), true)) {
            this.completeclicks++;
            if (this.DoubleClicking.isEnabled() && Math.random() * 100.0 < (double)this.DoubleClickChance.getValue()) {
                this.completeclicks++;
            }

            this.updatecps();
        }

        this.completeclicks = (int)Math.min((float)this.completeclicks, this.MaxClicksPerTick.getValue());
    }

    private void updatecps() {
        String var1 = this.CPSMode.getCurrentMode();
        switch (var1) {
            case "Random":
                this.nextcps = MathematicHelper.randomizeFloat(this.CpsMin.getValue(), this.CpsMax.getValue());
                break;
            case "Smooth":
                double chancetoincrease = 0.4;
                double chancetodincrease = 0.4;
                boolean smt = false;
                if (this.nextcps > this.CpsMin.getValue() && Math.random() <= chancetodincrease) {
                    this.nextcps--;
                    smt = true;
                }

                if (this.nextcps < this.CpsMax.getValue() && !smt && Math.random() <= chancetoincrease) {
                    this.nextcps++;
                    smt = true;
                }
                break;
            case "UpDown":
                float step = 1.0F;
                float rand121 = MathematicHelper.randomizeFloat(0.5F, 1.0F);
                if (this.cpsup) {
                    float delta = this.CpsMax.getValue() - this.nextcps;
                    step += (float)Math.round((delta - 1.0F) * rand121);
                    if (this.nextcps < this.CpsMax.getValue()) {
                        this.nextcps += step;
                    } else {
                        this.nextcps -= step;
                        this.cpsup = false;
                    }
                } else {
                    float delta = this.nextcps - this.CpsMin.getValue();
                    step += (float)Math.round((delta - 1.0F) * rand121);
                    if (this.nextcps > this.CpsMin.getValue()) {
                        this.nextcps -= step;
                    } else {
                        this.nextcps += step;
                        this.cpsup = true;
                    }
                }
        }
    }

    private static boolean usingautoclicker() {
        return mc.options.attackKey.isPressed();
    }
}
