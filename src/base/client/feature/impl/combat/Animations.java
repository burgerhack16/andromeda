package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.NotNull;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Animations extends Module {
    public static int spin = 0;
    public static NumberSetting speed;
    public static NumberSetting spinSpeed;
    public static BooleanSetting animation;
    public static BooleanSetting customspeed;
    public static BooleanSetting itemAnimation = new BooleanSetting("Item Animation", false, () -> true);
    public static BooleanSetting smallItem;
    public static BooleanSetting needtarget;
    public static BooleanSetting onlysword;
    public static ModeSetting swordAnim;
    public static ModeSetting itemAnim;
    public static NumberSetting x = new NumberSetting("X", 0.0F, -1.0F, 1.0F, 0.01F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting y = new NumberSetting("Y", 0.0F, -1.0F, 1.0F, 0.01F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting z = new NumberSetting("Z", 0.0F, -1.0F, 1.0F, 0.01F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting rotate = new NumberSetting("Rotate 1", 360.0F, -360.0F, 360.0F, 1.0F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting rotate2 = new NumberSetting("Rotate 2", 0.0F, -360.0F, 360.0F, 1.0F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting rotate3 = new NumberSetting("Rotate 3", 0.0F, -360.0F, 360.0F, 1.0F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting angle = new NumberSetting("Angle", 0.0F, -50.0F, 100.0F, 1.0F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting scale = new NumberSetting("Scale", 1.0F, -10.0F, 10.0F, 0.1F, () -> swordAnim.currentMode.equals("Custom"));
    public static NumberSetting smooth = new NumberSetting("Smooth", 3.0F, -10.0F, 10.0F, 0.1F, () -> swordAnim.currentMode.equals("Custom"));

    public Animations() {
        super(
            "Animations",
            "\u0414\u043e\u0431\u0430\u0432\u043b\u044f\u0435\u0442 \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u044e \u043d\u0430 \u043c\u0435\u0447",
            Type.Visuals
        );
        animation = new BooleanSetting("Animation", false, () -> true);
        customspeed = new BooleanSetting("Custom Speed", true, () -> true);
        speed = new NumberSetting("Smooth Attack", 8.0F, 1.0F, 20.0F, 1.0F, () -> customspeed.isEnabled());
        spinSpeed = new NumberSetting(
            "Spin Speed",
            4.0F,
            1.0F,
            10.0F,
            1.0F,
            () -> animation.isEnabled() && swordAnim.currentMode.equals("Astolfo") || swordAnim.currentMode.equals("Spin") || itemAnimation.isEnabled()
        );
        smallItem = new BooleanSetting("Mini Item", false, () -> true);
        needtarget = new BooleanSetting("Need Target", true, () -> animation.isEnabled());
        onlysword = new BooleanSetting("Only Sword", true, () -> animation.isEnabled());
        swordAnim = new ModeSetting(
            "Mode",
            "NeverHook",
            () -> animation.isEnabled(),
            "NeverHook",
            "Spin",
            "Astolfo",
            "Custom",
            "Neutral",
            "Exhibition",
            "Gothaj",
            "Swong",
            "Stab",
            "Coocking"
        );
        itemAnim = new ModeSetting("Item Animation Mode", "Spin", () -> itemAnimation.isEnabled(), "360", "Spin");
        this.addSettings(
            new Setting[]{
                needtarget, animation, swordAnim, itemAnimation, itemAnim, speed, spinSpeed, x, y, z, rotate, rotate2, rotate3, angle, scale, smooth, smallItem
            }
        );
    }

    @Override
    public void onEnable() {
        spin = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        this.setSuffix(swordAnim.getCurrentMode());
    }

    public static int animspeed() {
        return Client.instance.featureManager.getModuleByClass(Animations.class).getState() && customspeed.isEnabled() ? (int)speed.getValue() : -1;
    }

    public static void generateswing(
        HeldItemRenderer instance,
        float p_187457_5_,
        float p_187457_7_,
        MatrixStack ps,
        int sided,
        Arm humanoidArm,
        float p_187457_2_,
        float oMainHandHeight,
        float mainHandHeight,
        boolean bl2
    ) {
        if (mc.player != null) {
            float f = -0.4F * MathHelper.sin(MathHelper.sqrt(p_187457_5_) * (float) Math.PI);
            float f1 = 0.2F * MathHelper.sin(MathHelper.sqrt(p_187457_5_) * (float) (Math.PI * 2));
            float f2 = -0.2F * MathHelper.sin(p_187457_5_ * (float) Math.PI);
            int i = bl2 ? 1 : -1;
            float equipProgress = 1.0F - (oMainHandHeight + (mainHandHeight - oMainHandHeight) * p_187457_2_);
            float swingProgress = mc.player.getHandSwingProgress(p_187457_2_);
            float convertedProgress = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
            String mode = swordAnim.getCurrentMode();
            switch (mode) {
                case "NeverHook":
                    transformFirstPersonItem(ps, equipProgress / 3.0F, swingProgress);
                    applyCustomTransform(ps);
                    break;
                case "Coocking":
                    transformFirstPersonItem(ps, 0.0F, 0.0F);
                    applyCustomTransform(ps);
                    ps.translate(0.35F, 0.3F, 0.3F);
                    float spinAngle = (float)(spin * 16);
                    Vector3f spinAxis = new Vector3f(1.0F, 1.0F, 0.0F).normalize();
                    ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)spinAngle), spinAxis.x(), spinAxis.y(), spinAxis.z())));
                    spin++;
                    break;
                case "Spin":
                    transformFirstPersonItem(ps, 0.0F, 0.0F);
                    applyCustomTransform(ps);
                    ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians(45.0), 0.0F, 1.0F, 0.0F)));
                    ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)((float)spin * spinSpeed.getValue())), 1.0F, 0.0F, 0.0F)));
                    spin++;
                    break;
                case "Astolfo":
                    Vector3f spinAxis2 = new Vector3f(0.0F, 0.0F, -0.1F).normalize();
                    ps.multiply(
                        new Quaternionf(
                            new AxisAngle4f(
                                (float)Math.toRadians((double)((float)(System.currentTimeMillis() / 16L * (long)((int)spinSpeed.getValue()) % 360L))),
                                spinAxis2.x(),
                                spinAxis2.y(),
                                spinAxis2.z()
                            )
                        )
                    );
                    transformFirstPersonItem(ps, 0.0F, 0.0F);
                    applyCustomTransform(ps);
                    break;
                case "Neutral":
                    transformFirstPersonItem(ps, 0.0F, 0.0F);
                    applyCustomTransform(ps);
                    break;
                case "Custom":
                    ps.multiply(
                        new Quaternionf(
                            new AxisAngle4f((float)Math.toRadians((double)angle.getValue()), rotate.getValue(), rotate2.getValue(), rotate3.getValue())
                        )
                    );
                    ps.translate(x.getValue(), y.getValue(), z.getValue());
                    transformFirstPersonItem(ps, equipProgress / smooth.getValue(), swingProgress);
                    applyCustomTransform(ps);
                    break;
                case "Exhibition":
                    transformFirstPersonItem(ps, equipProgress / 2.0F, 0.0F);
                    ps.translate(0.35F, -0.2F, -0.5F);
                    ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)(-convertedProgress * 31.0F)), 1.0F, 0.0F, 2.0F)));
                    ps.multiply(
                        new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)(-convertedProgress * 33.0F)), 1.5F, convertedProgress / 1.1F, 0.0F))
                    );
                    applyCustomTransform(ps);
                    break;
                case "Gothaj":
                    transformFirstPersonItem(ps, equipProgress / 2.0F, 0.0F);
                    ps.translate(0.35F, -0.2F, -0.5F);
                    ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)(-convertedProgress * 30.0F)), 1.0F, 0.0F, 2.0F)));
                    ps.multiply(
                        new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)(-convertedProgress * 44.0F)), 1.5F, convertedProgress / 1.2F, 0.0F))
                    );
                    applyCustomTransform(ps);
                    break;
                case "Swong":
                    transformFirstPersonItem(ps, equipProgress / 2.0F, swingProgress);
                    ps.multiply(
                        new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)(convertedProgress * 15.0F)), -convertedProgress, -0.0F, 9.0F))
                    );
                    ps.multiply(
                        new Quaternionf(new AxisAngle4f((float)Math.toRadians((double)(convertedProgress * 40.0F)), 1.0F, -convertedProgress / 2.0F, -0.0F))
                    );
                    ps.translate(0.0F, 0.2F, 0.0F);
                    applyCustomTransform(ps);
                    break;
                case "Stab":
                    float stabSpin = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    ps.translate(-0.5, 0.3F, -0.6F + (double)(-stabSpin) * 0.7);
                    Vector3f axis = new Vector3f(0.0F, 0.0F, 0.1F);
                    ps.multiply(new Quaternionf().rotationAxis((float)Math.toRadians(330.0), axis));
                    axis = new Vector3f(0.0F, 0.1F, 0.0F);
                    ps.multiply(new Quaternionf().rotationAxis((float)Math.toRadians(325.0), axis));
                    axis = new Vector3f(0.1F, 0.0F, 0.0F);
                    ps.multiply(new Quaternionf().rotationAxis((float)Math.toRadians(350.0), axis));
                    transformFirstPersonItem(ps, 0.0F, 0.0F);
                    applyCustomTransform(ps);
            }
        }
    }

    private static void applyCustomTransform(MatrixStack ps) {
        ps.translate(-0.5F, 0.08F, 0.0F);
        ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians(20.0), 0.0F, 1.0F, 0.0F)));
        ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians(-80.0), 1.0F, 0.0F, 0.0F)));
        ps.multiply(new Quaternionf(new AxisAngle4f((float)Math.toRadians(20.0), 0.0F, 1.0F, 0.0F)));
        if (Client.instance.featureManager.getModuleByClass(Animations.class).getState()) {
            if (smallItem.isEnabled()) {
                ps.scale(0.7F, 0.7F, 0.7F);
            } else if (swordAnim.currentMode.equals("Custom")) {
                float scale = Animations.scale.getValue();
                ps.scale(scale, scale, scale);
            }
        }
    }

    private boolean shouldUseCustomAnimation() {
        return Client.instance.featureManager.getModuleByClass(Animations.class).getState()
            && animation.isEnabled()
            && Client.instance.featureManager.getModuleByClass(KillAuraNew.class).getState()
            && KillAuraNew.lasttarget != null
            && mc.player.distanceTo(KillAuraNew.lasttarget) <= KillAuraNew.range.getValue();
    }

    private static void transformFirstPersonItem(MatrixStack poseStack, float equipProgress, float swingProgress) {
        poseStack.translate(0.56F, -0.44F, -0.71999997F);
        poseStack.translate(0.0F, equipProgress * -0.6F, 0.0F);
        poseStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F));
        float f = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
        float f2 = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
        poseStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f2 * -20.0F));
        if (f2 != 0.0F) {
            Vector3f axis = new Vector3f(0.01F, 0.0F, 0.0F);
            poseStack.multiply(new Quaternionf().rotationAxis(f2 * -80.0F * (float) (Math.PI / 180.0), axis));
        }

        poseStack.translate(0.4F, 0.2F, 0.2F);
    }

    private void translate(MatrixStack poseStack) {
        poseStack.translate(-0.5F, 0.08F, 0.0F);
        poseStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
        poseStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
        poseStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
        if (Client.instance.featureManager.getModuleByClass(Animations.class).getState()) {
            if (smallItem.isEnabled()) {
                poseStack.scale(0.7F, 0.7F, 0.7F);
            } else if ("Custom".equals(swordAnim.getCurrentMode())) {
                float scale = Animations.scale.getValue();
                poseStack.scale(scale, scale, scale);
            }
        }
    }

    private void applyEquipOffset(@NotNull MatrixStack matrices, Arm arm, float equipProgress) {
        int i = arm == Arm.RIGHT ? 1 : -1;
        matrices.translate((float)i * 0.56F, -0.52F + equipProgress * -0.6F, -0.72F);
    }
}
