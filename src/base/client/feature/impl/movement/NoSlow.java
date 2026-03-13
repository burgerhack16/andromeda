package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnSlow;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;

public class NoSlow extends Module {
    int index1 = 0;
    int index2 = 0;
    int index3 = 0;
    int index4 = 0;
    int index5 = 0;
    int index6 = 0;
    int prevslotid = 0;
    boolean nextspoof = false;
    boolean wasitemused = false;
    public NumberSetting percentage;
    public NumberSetting StrictAmount;
    public static ModeSetting motionMode;
    public static ModeSetting consumeMode;
    public static ModeSetting blockingMode;
    public static ModeSetting shieldMode;
    public static ModeSetting bowMode;
    public static BooleanSetting CancelSlotChange = new BooleanSetting("Cancel Slot Change", true, () -> true);
    public static BooleanSetting AllowSprint;
    public static BooleanSetting MatrixCSD;
    public static BooleanSetting MatrixSlowDiag;

    public NoSlow() {
        super(
            "NoSlow",
            "\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d\u0438\u0435 \u043f\u0440\u0438 \u0438\u0441\u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u043d\u0438\u0438 \u0435\u0434\u044b \u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432",
            Type.Movement
        );
        motionMode = new ModeSetting(
            "Motion Mode",
            "\u0412\u044b\u0431\u043e\u0440 \u044d\u0442\u043e\u0433\u043e \u043c\u043e\u0434\u0430 \u043d\u0430 None \u043f\u043e\u0437\u0432\u043e\u043b\u0438\u0442 \u043b\u0443\u0447\u0448\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0438\u0442\u044c \u043c\u043e\u0434\u0443\u043b\u044c",
            "Matrix1",
            () -> true,
            "Vanilla",
            "Grim",
            "Strict",
            "Matrix1",
            "Matrix2"
        );
        consumeMode = new ModeSetting("Consume Mode", "Matrix1", () -> true, "Vanilla", "Grim", "Strict", "Matrix1", "Matrix2");
        blockingMode = new ModeSetting("Blocking Mode", "Matrix1", () -> true, "Vanilla", "Grim", "Strict", "Matrix1", "Matrix2");
        shieldMode = new ModeSetting("Shield Mode", "Matrix1", () -> true, "Vanilla", "Grim", "Strict", "Matrix1", "Matrix2");
        bowMode = new ModeSetting("Bow Mode", "Matrix1", () -> true, "Vanilla", "Grim", "Strict", "Matrix1", "Matrix2");
        this.percentage = new NumberSetting("Percentage", 100.0F, 0.0F, 100.0F, 1.0F, () -> consumeMode.getCurrentMode().equals("Vanilla"));
        this.StrictAmount = new NumberSetting("StrictAmount", 2.0F, 1.0F, 10.0F, 1.0F, () -> consumeMode.getCurrentMode().equals("Strict"));
        AllowSprint = new BooleanSetting("Allow Sprint", true, () -> true);
        MatrixCSD = new BooleanSetting("Damage", true, () -> consumeMode.getCurrentMode().contains("Matrix"));
        MatrixSlowDiag = new BooleanSetting("MatrixSlowDiag", false, () -> consumeMode.getCurrentMode().contains("Matrix"));
        this.addSettings(
            new Setting[]{
                motionMode,
                consumeMode,
                blockingMode,
                shieldMode,
                bowMode,
                this.StrictAmount,
                this.percentage,
                AllowSprint,
                CancelSlotChange,
                MatrixCSD,
                MatrixSlowDiag
            }
        );
    }

    @Override
    public void onEnable() {
        this.index2 = 0;
        this.index1 = 0;
        this.index5 = 0;
        this.index6 = 0;
        this.index4 = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void onSlow(EventOnSlow e) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = motionMode.currentMode;
        switch (var3) {
            case "Polar":
                if (mc.player.getItemUseTime() > 0 && mc.player.getItemUseTimeLeft() != 0) {
                    e.mult = mc.player.getVelocity().getY() > 0.0 ? 0.28F : 0.21F;
                }
                break;
            case "Grim":
                if (mc.player.getItemUseTime() != 0 && mc.player.getItemUseTime() % 2 == 0) {
                    e.mult = 1.0F;
                    mc.player.setSprinting(true);
                }
                break;
            case "Vanilla":
                e.mult = this.percentage.getValue() / 100.0F;
                break;
            case "Strict":
                if (mc.player.getItemUseTime() != 0 && (float)mc.player.getItemUseTime() % this.StrictAmount.getValue() == 0.0F) {
                    e.mult = 1.0F;
                }
                break;
            case "Matrix1":
                if (ACUtil.matrixisusingitem()) {
                    if (!mc.player.isUsingItem() && (double)e.mult > 0.9) {
                        e.mult = 0.2F;
                        return;
                    }

                    if ((pc.lastVeltimer.hasTimeElapsed(1300L, false) || !MatrixCSD.isEnabled())
                        && !this.nextspoof
                        && !mc.player.isTouchingWater()
                        && !mc.player.isInSneakingPose()) {
                        if (mc.player.isOnGround()) {
                            if (MoveUtil.motYstateh()) {
                                e.mult = 1.0F;
                            } else {
                                e.mult = 0.54F;
                            }

                            this.index2 = 0;
                        } else {
                            e.mult = 0.694F;
                        }

                        if (this.index1 % 3 == 0 && this.index1 % 12 != 0) {
                            e.mult = 1.0F;
                        }

                        if (MoveUtil.getmf() != 0.0F && MoveUtil.getms() != 0.0F && MatrixSlowDiag.isEnabled()) {
                            e.mult = (float)((double)e.mult * 0.7);
                        }

                        e.mult = Math.min(e.mult, 1.0F);
                    } else {
                        e.mult = 1.0F;
                        this.index1 = 0;
                    }

                    this.nextspoof = false;
                    this.index1++;
                    this.index2++;
                } else {
                    this.index6 = 0;
                    this.index5 = 0;
                    this.index1 = 0;
                    this.index2 = 0;
                }

                this.index6 = this.index4;
                this.index4 = mc.player.isUsingItem() ? 1 : 0;
                break;
            case "Matrix2":
                if (ACUtil.matrixisusingitem()) {
                    if (!mc.player.isUsingItem() && (double)e.mult > 0.9) {
                        e.mult = 0.2F;
                        return;
                    }

                    if (mc.player.isOnGround()) {
                        if (MoveUtil.motYstateh()) {
                            e.mult = 1.0F;
                        } else {
                            e.mult = 0.54F;
                        }
                    } else {
                        e.mult = 0.694F;
                    }

                    if (MoveUtil.getmf() != 0.0F && MoveUtil.getms() != 0.0F && MatrixSlowDiag.isEnabled()) {
                        e.mult = (float)((double)e.mult * 0.7);
                    }

                    e.mult = Math.min(e.mult, 1.0F);
                }
            case "None":
        }
    }
}
