package base.client.feature.impl.combat;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.entity.LivingEntity;

public class KeepSprint extends Module {
    public static BooleanSetting KeepSmarrt = new BooleanSetting(
        "KeepSprint Smart",
        "\u0411\u0443\u0434\u0435\u0442 \u043f\u0440\u043e\u0432\u0435\u0440\u044f\u0442\u044c \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0442\u0435\u043b\u044c\u043d\u043e \u043b\u0438 \u043d\u0435 \u043d\u0443\u0436\u043d\u043e \u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d\u0438\u0435 \u043f\u043e\u0441\u043b\u0435 \u0443\u0434\u0430\u0440\u0430",
        false,
        () -> true
    );
    public static ModeSetting GroundCondition = new ModeSetting("Ground Condition", "Last-NextTick", () -> true, "LastTick", "NextTick", "Last-NextTick");
    public static NumberSetting MaxHurtTime = new NumberSetting(
        "Max HurtTime",
        "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0432\u0440\u0435\u043c\u0435\u043d\u0438 \u043f\u0440\u043e\u0448\u043b\u043e \u0441 \u0443\u0434\u0430\u0440\u0430 \u043f\u043e \u043f\u0440\u043e\u0442\u0438\u0432\u043d\u0438\u043a\u0443 \u0447\u0442\u043e\u0431\u044b \u0437\u0430\u0440\u0430\u0431\u043e\u0442\u0430\u043b KeepSprint",
        10.0F,
        0.0F,
        10.0F,
        1.0F,
        () -> true
    );
    public static NumberSetting HitChance = new NumberSetting(
        "Hit Chance",
        "\u0428\u0430\u043d\u0441, \u0447\u0442\u043e \u0438\u0433\u0440\u043e\u043a \u043d\u0435 \u0431\u0443\u0434\u0435\u0442 \u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d \u043f\u043e\u0441\u043b\u0435 \u0430\u0442\u0430\u043a\u0438",
        100.0F,
        0.0F,
        100.0F,
        1.0F,
        () -> true
    );
    public static ModeSetting KeepSmarrtCondition = new ModeSetting(
        "KeepSprint Smart Condition",
        "Motion \u043f\u0440\u043e\u0432\u0435\u0440\u044f\u0435\u0442 \u0435\u0441\u043b\u0438 \u0442\u044b \u043e\u0442\u0434\u0430\u043b\u044f\u0435\u0448\u0441\u044f \u043e\u0442 \u043f\u0440\u043e\u0442\u0438\u0432\u043d\u0438\u043a\u0430 \u0442\u043e \u0440\u0435\u0434\u044c\u044e\u0441\u0438\u0442\u044c",
        "Motion",
        () -> KeepSmarrt.isEnabled(),
        "HurtTime",
        "Motion"
    );
    public static NumberSetting SmartHurtTime = new NumberSetting(
        "Smart HurtTime",
        "\u0423\u0447\u0438\u0442\u044b\u0432\u0430\u0435\u0442 \u0432\u0440\u0435\u043c\u044f \u043e\u0442 \u043f\u043e\u0441\u043b\u0435\u0434\u043d\u0435\u0439 \u0430\u0442\u0430\u043a\u0438 \u043f\u043e \u0442\u0435\u0431\u0435, \u0447\u0442\u043e\u0431\u044b \u0437\u0430\u0440\u0435\u0434\u044c\u044e\u0441\u0438\u0442\u044c",
        0.0F,
        0.0F,
        9.0F,
        1.0F,
        () -> KeepSmarrtCondition.isVisible() && KeepSmarrtCondition.getCurrentMode().equals("HurtTime")
    );
    public static BooleanSetting GmodifierS = new BooleanSetting("Smart Ground modifier", true, () -> KeepSmarrt.isEnabled());
    public static BooleanSetting NoGmodifierS = new BooleanSetting("Smart NoGround modifier", true, () -> KeepSmarrt.isEnabled());
    public static ModeSetting GsavesprintModeS = new ModeSetting(
        "Smart Ground Sprint", "Save", () -> KeepSmarrt.isEnabled() && GmodifierS.isEnabled(), "Save", "Sprint", "NoSprint"
    );
    public static ModeSetting NoGsavesprintModeS = new ModeSetting(
        "Smart NoGround Sprint", "Save", () -> KeepSmarrt.isEnabled() && NoGmodifierS.isEnabled(), "Save", "Sprint", "NoSprint"
    );
    public static BooleanSetting GmodifymotionS = new BooleanSetting("Smart Ground modify motion", true, () -> KeepSmarrt.isEnabled() && GmodifierS.isEnabled());
    public static BooleanSetting NoGmodifymotionS = new BooleanSetting(
        "Smart NoGround modify motion", true, () -> KeepSmarrt.isEnabled() && NoGmodifierS.isEnabled()
    );
    public static NumberSetting GmultS = new NumberSetting(
        "Smart Ground Multiply", 1.0F, 0.0F, 1.0F, 0.01F, () -> KeepSmarrt.isEnabled() && GmodifierS.isEnabled() && GmodifymotionS.isEnabled()
    );
    public static NumberSetting NoGmultS = new NumberSetting(
        "Smart NoGround Multiply", 1.0F, 0.0F, 1.0F, 0.01F, () -> KeepSmarrt.isEnabled() && NoGmodifierS.isEnabled() && NoGmodifymotionS.isEnabled()
    );
    public static BooleanSetting Gmodifier = new BooleanSetting(
        "Ground modifier",
        "\u0415\u0441\u043b\u0438 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u043e \u0442\u043e \u043c\u043e\u0436\u043d\u043e \u043d\u0430\u0441\u0442\u0440\u043e\u0438\u0442\u044c \u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d\u0438\u0435 \u043d\u0430 \u0437\u0435\u043c\u043b\u0435",
        true,
        () -> true
    );
    public static BooleanSetting NoGmodifier = new BooleanSetting(
        "NoGround modifier",
        "\u0415\u0441\u043b\u0438 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u043e \u0442\u043e \u043c\u043e\u0436\u043d\u043e \u043d\u0430\u0441\u0442\u0440\u043e\u0438\u0442\u044c \u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d\u0438\u0435 \u043d\u0435 \u043d\u0430 \u0437\u0435\u043c\u043b\u0435",
        true,
        () -> true
    );
    public static ModeSetting GsavesprintMode = new ModeSetting("Ground Sprint", "Save", () -> Gmodifier.isEnabled(), "Save", "Sprint", "NoSprint");
    public static ModeSetting NoGsavesprintMode = new ModeSetting("NoGround Sprint", "Save", () -> NoGmodifier.isEnabled(), "Save", "Sprint", "NoSprint");
    public static BooleanSetting Gmodifymotion = new BooleanSetting("Ground modify motion", true, () -> Gmodifier.isEnabled());
    public static BooleanSetting NoGmodifymotion = new BooleanSetting("NoGround modify motion", true, () -> NoGmodifier.isEnabled());
    public static NumberSetting Gmult = new NumberSetting("Ground Multiply", 1.0F, 0.0F, 1.0F, 0.01F, () -> Gmodifier.isEnabled() && Gmodifymotion.isEnabled());
    public static NumberSetting NoGmult = new NumberSetting(
        "NoGround Multiply", 1.0F, 0.0F, 1.0F, 0.01F, () -> NoGmodifier.isEnabled() && NoGmodifymotion.isEnabled()
    );

    public KeepSprint() {
        super(
            "KeepSprint",
            "\u041f\u043e\u0432\u0437\u043e\u043b\u044f\u0435\u0442 \u0440\u0435\u0434\u0430\u043a\u0442\u0438\u0440\u043e\u0432\u0430\u0442\u044c \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0438\u0433\u0440\u043e\u043a\u0430 \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435",
            Type.Combat
        );
        this.addSettings(
            new Setting[]{
                KeepSmarrt,
                GroundCondition,
                MaxHurtTime,
                HitChance,
                KeepSmarrtCondition,
                SmartHurtTime,
                GmodifierS,
                GsavesprintModeS,
                GmodifymotionS,
                GmultS,
                NoGmodifierS,
                NoGsavesprintModeS,
                NoGmodifymotionS,
                NoGmultS,
                Gmodifier,
                GsavesprintMode,
                Gmodifymotion,
                Gmult,
                NoGmodifier,
                NoGsavesprintMode,
                NoGmodifymotion,
                NoGmult
            }
        );
    }

    public static void modifysprint(boolean msprint, boolean mmot) {
        boolean smartmodify = false;
        boolean isground = mc.player.isOnGround();
        if (GroundCondition.getCurrentMode().equals("LastTick")) {
            isground = pc.LastGround;
        } else if (GroundCondition.getCurrentMode().equals("Last-NextTick") && pc.LastGround) {
            isground = true;
        }

        if (Math.random() * 100.0 > (double)HitChance.getValue()
            || pc.lastattackentity != null && (float)((LivingEntity)pc.lastattackentity).hurtTime > MaxHurtTime.getValue()) {
            if (msprint) {
                mc.player.setSprinting(false);
            } else {
                MoveUtil.mult2ds(0.6);
            }
        } else {
            if (KeepSmarrt.isEnabled() && isgoodmotion()) {
                smartmodify = true;
                if (isground) {
                    if (GmodifierS.isEnabled()) {
                        if (msprint && !GsavesprintModeS.getCurrentMode().equals("Save")) {
                            mc.player.setSprinting(GsavesprintModeS.getCurrentMode().equals("Sprint"));
                        }

                        if (mmot) {
                            if (GmodifymotionS.isEnabled()) {
                                MoveUtil.mult2ds((double)GmultS.getValue());
                            } else {
                                MoveUtil.mult2ds(0.6);
                            }
                        }
                    } else {
                        smartmodify = false;
                    }
                } else if (NoGmodifierS.isEnabled()) {
                    if (msprint && !NoGsavesprintModeS.getCurrentMode().equals("Save")) {
                        mc.player.setSprinting(NoGsavesprintModeS.getCurrentMode().equals("Sprint"));
                    }

                    if (mmot) {
                        if (NoGmodifymotionS.isEnabled()) {
                            MoveUtil.mult2ds((double)NoGmultS.getValue());
                        } else {
                            MoveUtil.mult2ds(0.6);
                        }
                    }
                } else {
                    smartmodify = false;
                }
            }

            if (!smartmodify) {
                if (isground) {
                    if (Gmodifier.isEnabled()) {
                        if (msprint && !GsavesprintMode.getCurrentMode().equals("Save")) {
                            mc.player.setSprinting(GsavesprintMode.getCurrentMode().equals("Sprint"));
                        }

                        if (mmot) {
                            if (Gmodifymotion.isEnabled()) {
                                MoveUtil.mult2ds((double)Gmult.getValue());
                            } else {
                                MoveUtil.mult2ds(0.6);
                            }
                        }
                    } else if (mmot) {
                        MoveUtil.mult2ds(0.6);
                    } else {
                        mc.player.setSprinting(false);
                    }
                } else if (NoGmodifier.isEnabled()) {
                    if (msprint && !NoGsavesprintMode.getCurrentMode().equals("Save")) {
                        mc.player.setSprinting(NoGsavesprintMode.getCurrentMode().equals("Sprint"));
                    }

                    if (mmot) {
                        if (NoGmodifymotion.isEnabled()) {
                            MoveUtil.mult2ds((double)NoGmult.getValue());
                        } else {
                            MoveUtil.mult2ds(0.6);
                        }
                    }
                } else if (mmot) {
                    MoveUtil.mult2ds(0.6);
                } else {
                    mc.player.setSprinting(false);
                }
            }
        }
    }

    static boolean isgoodmotion() {
        return KeepSmarrtCondition.getCurrentMode().equals("Motion")
            ? RotationUtils.yawdiff(MoveUtil.getdir(true), MoveUtil.getmovedir()) < 30.0F
            : (float)mc.player.hurtTime <= SmartHurtTime.getValue();
    }
}
