package base.client.feature.impl.movement;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;

public class FastClimb extends Module {
    public static boolean strafefastladdermatrixexempt = false;
    public static ModeSetting ladderMode;
    public static NumberSetting ladderSpeed;
    public static NumberSetting ladderTimer;
    public static NumberSetting ladderMatrixDelay;
    boolean wasclimb = false;
    int ticks = 0;

    public FastClimb() {
        super(
            "FastClimb",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u043e \u0437\u0430\u0431\u0438\u0440\u0430\u0442\u044c\u0441\u044f \u043f\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0430\u043c \u0438 \u043b\u0438\u0430\u043d\u0430\u043c",
            Type.Movement
        );
        ladderMode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix", "Timer", "Vanilla", "Grim", "Funtime");
        ladderSpeed = new NumberSetting("Ladder Speed", 0.5F, 0.01F, 1.0F, 0.01F, () -> ladderMode.currentMode.equals("Vanilla"));
        ladderTimer = new NumberSetting("Ladder Timer", 1.5F, 1.0F, 10.0F, 0.01F, () -> ladderMode.currentMode.equals("Timer"));
        ladderMatrixDelay = new NumberSetting("Ladder Matrix Delay", 11.0F, 2.0F, 40.0F, 1.0F, () -> ladderMode.currentMode.equals("Matrix"));
        this.addSettings(new Setting[]{ladderMode, ladderSpeed, ladderTimer, ladderMatrixDelay});
    }

    @Override
    public void onEnable() {
        this.wasclimb = false;
        this.ticks = 0;
        strafefastladdermatrixexempt = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void onPreMotion(EventOnMovePost event) {
        this.setSuffix(ladderMode.getCurrentMode());
        if (mc.player != null && mc.world != null) {
            String var2 = ladderMode.getCurrentMode();
            switch (var2) {
                case "Timer":
                    if (mc.player.isClimbing() && mc.player.horizontalCollision && MoveUtil.getms() == 0.0F && MoveUtil.getmf() != 0.0F) {
                        TimerUtil.setTimerspeed(ladderTimer.getValue());
                        this.wasclimb = true;
                    } else {
                        if (this.wasclimb) {
                            TimerUtil.setTimerspeed(1.0F);
                        }

                        this.wasclimb = false;
                    }
                    break;
                case "Grim":
                    if (mc.player.isClimbing() && mc.player.horizontalCollision) {
                        if (mc.player.isOnGround()) {
                            MoveUtil.setmotY(0.42);
                        }

                        if (MoveUtil.getspeed2() < 0.06) {
                            MoveUtil.addmotY(0.0599);
                        }
                    }
                    break;
                case "Vanilla":
                    if (mc.player.isClimbing() && mc.player.horizontalCollision && MoveUtil.ismovinginput()) {
                        MoveUtil.addmotY((double)ladderSpeed.getValue());
                    }
                    break;
                case "Funtime":
                    if (mc.player.isClimbing() && mc.player.horizontalCollision && MoveUtil.ismovinginput()) {
                        MoveUtil.addmotY(0.09);
                    }
            }
        }
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        this.setSuffix(ladderMode.getCurrentMode());
        if (mc.player != null && mc.world != null) {
            String var2 = ladderMode.getCurrentMode();
            switch (var2) {
                case "Matrix":
                    if (mc.player.isClimbing() && MoveUtil.getms() == 0.0F && MoveUtil.getmf() != 0.0F) {
                        if ((float)this.ticks == ladderMatrixDelay.getValue()) {
                            MoveUtil.stop3();
                            if (mc.player.horizontalCollision) {
                                MoveUtil.smartstrafe(-0.13);
                                strafefastladdermatrixexempt = true;
                            }
                        }

                        if ((float)this.ticks >= ladderMatrixDelay.getValue() + 1.0F) {
                            this.ticks = 0;
                            MoveUtil.stop3();
                            MoveUtil.setmotY(0.998);
                            MoveUtil.smartstrafe(-0.13);
                            strafefastladdermatrixexempt = true;
                        }

                        this.ticks++;
                    } else {
                        this.ticks = 0;
                    }
            }
        }
    }
}
