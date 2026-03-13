package base.client.helpers.utils;

import base.client.Client;
import base.client.feature.impl.movement.Speed;
import base.client.feature.impl.movement.TargetStrafe;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;

public class MoveUtil {
    static MinecraftClient mc = MinecraftClient.getInstance();
    public static boolean lastInWeb = false;
    public static boolean isHoping = false;
    public static boolean isFreezing = false;
    public static boolean NoCliping = false;

    public MoveUtil() {
    }

    public static boolean YawAimNeedChange() {
        return TargetStrafe.lastneedspoof;
    }

    public static float getBestYaw(float yaw) {
        if (TargetStrafe.lastneedspoof) {
            yaw = TargetStrafe.lastyawspoof;
        }

        return yaw;
    }

    public static float getDirection(float yaw) {
        return getDirection(yaw, mc.player.input.getMovementInput().x, mc.player.input.getMovementInput().y);
    }

    public static boolean isdiag() {
        return getmf() != 0.0F && getms() != 0.0F;
    }

    public static float getDirection(float yaw, float movementForward, float movementSideways) {
        if (movementForward > 0.0F) {
            yaw += 0.0F;
        } else if (movementForward < 0.0F) {
            yaw += 180.0F;
        }

        float forward = 1.0F;
        if (movementForward != 0.0F) {
            forward = 0.5F;
        }

        if (movementSideways > 0.0F) {
            yaw += 90.0F * forward;
        } else if (movementSideways < 0.0F) {
            yaw -= 90.0F * forward;
        }

        return MathHelper.wrapDegrees(yaw);
    }

    public static double[] forward(double d) {
        float f = mc.player.input.getMovementInput().x;
        float f2 = mc.player.input.getMovementInput().y;
        float f3 = mc.player.getYaw();
        if (f != 0.0F) {
            if (f2 > 0.0F) {
                f3 += (float)(f > 0.0F ? -45 : 45);
            } else if (f2 < 0.0F) {
                f3 += (float)(f > 0.0F ? 45 : -45);
            }

            f2 = 0.0F;
            if (f > 0.0F) {
                f = 1.0F;
            } else if (f < 0.0F) {
                f = -1.0F;
            }
        }

        double d2 = Math.sin(Math.toRadians((double)(f3 + 90.0F)));
        double d3 = Math.cos(Math.toRadians((double)(f3 + 90.0F)));
        double d4 = (double)f * d * d3 + (double)f2 * d * d2;
        double d5 = (double)f * d * d2 - (double)f2 * d * d3;
        return new double[]{d4, d5};
    }

    public static void addmotX(double motx) {
        mc.player.addVelocityInternal(new Vec3d(motx, 0.0, 0.0));
    }

    public static void addmotY(double moty) {
        mc.player.addVelocityInternal(new Vec3d(0.0, moty, 0.0));
    }

    public static void addmotZ(double motz) {
        mc.player.addVelocityInternal(new Vec3d(0.0, 0.0, motz));
    }

    public static void addmotXZ(double motx, double motz) {
        mc.player.addVelocityInternal(new Vec3d(motx, 0.0, motz));
    }

    public static void addmotXYZ(double motx, double moty, double motz) {
        mc.player.addVelocityInternal(new Vec3d(motx, moty, motz));
    }

    public static void setmotX(double motx) {
        mc.player.setVelocity(motx, mc.player.getVelocity().getY(), mc.player.getVelocity().getZ());
    }

    public static void setmotY(double moty) {
        mc.player.setVelocity(mc.player.getVelocity().getX(), moty, mc.player.getVelocity().getZ());
    }

    public static void setmotZ(double motz) {
        mc.player.setVelocity(mc.player.getVelocity().getX(), mc.player.getVelocity().getY(), motz);
    }

    public static void setmotXZ(double motx, double motz) {
        mc.player.setVelocity(motx, mc.player.getVelocity().getY(), motz);
    }

    public static void setmotXYZ(double motx, double moty, double motz) {
        mc.player.setVelocity(motx, moty, motz);
    }

    public static void setmotXYZ(Vec3d mot) {
        mc.player.setVelocity(mot);
    }

    public static boolean ismovinginput() {
        return mc.player.input.getMovementInput().x != 0.0F || mc.player.input.getMovementInput().y != 0.0F;
    }

    public static boolean ismovingmfms() {
        return getmf() != 0.0F || getms() != 0.0F;
    }

    public static float getCurrMoveAngle() {
        return YawAimNeedChange() ? getBestYaw(mc.player.getYaw()) : mc.player.getYaw();
    }

    public static float getCurrMoveAngle2() {
        if (YawAimNeedChange()) {
            return mc.player.getYaw();
        } else {
            boolean isr = isRightDown();
            boolean isl = isLeftDown();
            boolean isf = isForDown();
            boolean isb = isBackDown();
            float startfloat = mc.player.getYaw();
            if (isb) {
                startfloat -= 180.0F;
            }

            boolean willmove = (isb || isf) && (!isb || !isf);
            if (!willmove) {
                if (isl) {
                    startfloat -= 90.0F;
                }

                if (isr) {
                    startfloat += 90.0F;
                }
            } else if (startfloat == mc.player.getYaw()) {
                if (isl) {
                    startfloat -= 45.0F;
                }

                if (isr) {
                    startfloat += 45.0F;
                }
            } else {
                if (isl) {
                    startfloat += 45.0F;
                }

                if (isr) {
                    startfloat -= 45.0F;
                }
            }

            return startfloat;
        }
    }

    public static void minssmartstrafe(double motion) {
        if (getspeed2() < motion) {
            ssmartstrafe(motion);
        }
    }

    public static void minsmartstrafe(double motion) {
        if (getspeed2() < motion) {
            smartstrafe(motion);
        }
    }

    public static void minstrafe(double motion) {
        if (getspeed2() < motion) {
            strafe(motion);
        }
    }

    public static void strafe(double motion) {
        double yawt = Math.toRadians((double)getCurrMoveAngle());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        setmotX(xt * motion);
        setmotZ(zt * motion);
    }

    public static void strafe() {
        double yawt = Math.toRadians((double)getCurrMoveAngle());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        double motx = mc.player.getVelocity().getX();
        double motz = mc.player.getVelocity().getZ();
        double sqrtt = Math.sqrt(motx * motx + motz * motz);
        setmotX(xt * sqrtt);
        setmotZ(zt * sqrtt);
    }

    public static double getspeed2() {
        double motx = mc.player.getVelocity().getX();
        double motz = mc.player.getVelocity().getZ();
        return Math.sqrt(motx * motx + motz * motz);
    }

    public static double getspeed3() {
        double motx = mc.player.getVelocity().getX();
        double moty = mc.player.getVelocity().getY();
        if (mc.player.isOnGround()) {
            moty = 0.0;
        }

        double motz = mc.player.getVelocity().getZ();
        return Math.sqrt(motx * motx + motz * motz + moty * moty);
    }

    public static void stop3() {
        mc.player.setVelocity(0.0, 0.0, 0.0);
    }

    public static void stop2() {
        setmotXZ(0.0, 0.0);
    }

    public static void maximize2speed(double speedd) {
        while (getspeed2() < speedd) {
            mult2ds(1.01);
        }
    }

    public static void maximize2speed(double speedd, double accuracity) {
        if (accuracity <= 1.0) {
            accuracity = 1.01;
        }

        while (getspeed2() < speedd) {
            mult2ds(accuracity);
        }
    }

    public static void limit2speed(double speedd) {
        while (getspeed2() > speedd) {
            mult2ds(0.999);
        }
    }

    public static void limit2speed(double speedd, double accuracity) {
        if (accuracity >= 1.0) {
            accuracity = 0.999;
        }

        while (getspeed2() > speedd) {
            mult2ds(accuracity);
        }
    }

    public static void limitY(double speedd, boolean otr) {
        if (!otr) {
            if (mc.player.getVelocity().getY() > speedd) {
                setmotY(speedd);
            }
        } else if (mc.player.getVelocity().getY() < speedd) {
            setmotY(speedd);
        }
    }

    public static void limitY(double speedd) {
        if (mc.player.getVelocity().getY() > speedd) {
            setmotY(speedd);
        }
    }

    public static void mult2ds(double mult) {
        setmotXZ(mc.player.getVelocity().getX() * mult, mc.player.getVelocity().getZ() * mult);
    }

    public static void mult3ds(double mult) {
        setmotXYZ(
            mc.player.getVelocity().getX() * mult,
            mc.player.getVelocity().getY() * mult,
            mc.player.getVelocity().getZ() * mult
        );
    }

    public static int motYstate() {
        int indexctnj = 0;
        if (mc.options.jumpKey.isPressed()) {
            indexctnj++;
        }

        boolean foufd = false;
        foufd = mc.options.sneakKey.isPressed();
        if (foufd) {
            indexctnj--;
        }

        return indexctnj;
    }

    public static boolean motYstateh() {
        return mc.options.jumpKey.isPressed() || checkhoping();
    }

    public static float getmf() {
        int indexctnj = 0;
        if (isForDown()) {
            indexctnj++;
        }

        if (isBackDown()) {
            indexctnj--;
        }

        return (float)indexctnj;
    }

    public static float getms() {
        int indexctnj = 0;
        if (isRightDown()) {
            indexctnj++;
        }

        if (isLeftDown()) {
            indexctnj--;
        }

        return (float)indexctnj;
    }

    public static float getmovedir() {
        return (float)MathHelper.wrapDegrees(
            mc.player.getVelocity().getZ() > 0.0
                ? Math.toDegrees(Math.atan(-mc.player.getVelocity().getX() / mc.player.getVelocity().getZ()))
                : Math.toDegrees(Math.atan(-mc.player.getVelocity().getX() / mc.player.getVelocity().getZ())) - 180.0
        );
    }

    public static float getdir() {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = mc.player.getYaw();
        if (!isr && !isb && !isl && !isf) {
            return -1.0F;
        } else {
            if (isb) {
                startfloat -= 180.0F;
            }

            boolean willmove = (isb || isf) && (!isb || !isf);
            if (!willmove) {
                if (isl) {
                    startfloat -= 90.0F;
                }

                if (isr) {
                    startfloat += 90.0F;
                }
            } else if (startfloat == mc.player.getYaw()) {
                if (isl) {
                    startfloat -= 45.0F;
                }

                if (isr) {
                    startfloat += 45.0F;
                }
            } else {
                if (isl) {
                    startfloat += 45.0F;
                }

                if (isr) {
                    startfloat -= 45.0F;
                }
            }

            if (!willmove) {
                willmove = (isl || isr) && (!isl || !isr);
            }

            if (YawAimNeedChange()) {
                startfloat = getCurrMoveAngle();
            }

            double yawt = Math.toRadians((double)startfloat);
            return !willmove ? -1.0F : startfloat;
        }
    }

    public static Vec3d getmovedir3(float yaw, float pitch, double length) {
        double yawRad = Math.toRadians((double)yaw);
        double pitchRad = Math.toRadians((double)pitch);
        double x = -Math.sin(yawRad) * Math.cos(pitchRad);
        double y = -Math.sin(pitchRad);
        double z = Math.cos(yawRad) * Math.cos(pitchRad);
        double norm = Math.sqrt(x * x + y * y + z * z);
        if (norm > 0.0) {
            x /= norm;
            y /= norm;
            z /= norm;
        }

        return new Vec3d(x * length, y * length, z * length);
    }

    public static float getdir(boolean yawdir) {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = mc.player.getYaw();
        if (YawAimNeedChange() && yawdir) {
            return getCurrMoveAngle();
        } else if (!isr && !isb && !isl && !isf) {
            return -1.0F;
        } else {
            if (isb) {
                startfloat -= 180.0F;
            }

            boolean willmove = (isb || isf) && (!isb || !isf);
            if (!willmove) {
                if (isl) {
                    startfloat -= 90.0F;
                }

                if (isr) {
                    startfloat += 90.0F;
                }
            } else if (startfloat == mc.player.getYaw()) {
                if (isl) {
                    startfloat -= 45.0F;
                }

                if (isr) {
                    startfloat += 45.0F;
                }
            } else {
                if (isl) {
                    startfloat += 45.0F;
                }

                if (isr) {
                    startfloat -= 45.0F;
                }
            }

            if (!willmove) {
                willmove = (isl || isr) && (!isl || !isr);
            }

            if (YawAimNeedChange() && yawdir) {
                startfloat = getCurrMoveAngle();
            }

            double yawt = Math.toRadians((double)startfloat);
            return !willmove ? -1.0F : startfloat;
        }
    }

    public static void strafewdir(double motion, float dir) {
        double yawt = Math.toRadians((double)dir);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        setmotXZ(xt * motion, zt * motion);
    }

    public static void smartstrafe(double motion) {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = mc.player.getYaw();
        if (isb) {
            startfloat -= 180.0F;
        }

        boolean willmove = (isb || isf) && (!isb || !isf);
        if (!willmove) {
            if (isl) {
                startfloat -= 90.0F;
            }

            if (isr) {
                startfloat += 90.0F;
            }
        } else if (startfloat == mc.player.getYaw()) {
            if (isl) {
                startfloat -= 45.0F;
            }

            if (isr) {
                startfloat += 45.0F;
            }
        } else {
            if (isl) {
                startfloat += 45.0F;
            }

            if (isr) {
                startfloat -= 45.0F;
            }
        }

        if (!willmove) {
            willmove = (isl || isr) && (!isl || !isr);
        }

        if (YawAimNeedChange()) {
            startfloat = getCurrMoveAngle();
        }

        double yawt = Math.toRadians((double)startfloat);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (willmove) {
            setmotXZ(xt * motion, zt * motion);
        }
    }

    public static void smartstrafe(double motion, float yaw) {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = yaw;
        if (isb) {
            startfloat = yaw - 180.0F;
        }

        boolean willmove = (isb || isf) && (!isb || !isf);
        if (!willmove) {
            if (isl) {
                startfloat -= 90.0F;
            }

            if (isr) {
                startfloat += 90.0F;
            }
        } else if (startfloat == yaw) {
            if (isl) {
                startfloat -= 45.0F;
            }

            if (isr) {
                startfloat += 45.0F;
            }
        } else {
            if (isl) {
                startfloat += 45.0F;
            }

            if (isr) {
                startfloat -= 45.0F;
            }
        }

        if (!willmove) {
            willmove = (isl || isr) && (!isl || !isr);
        }

        if (YawAimNeedChange()) {
            startfloat = getCurrMoveAngle();
        }

        double yawt = Math.toRadians((double)startfloat);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (willmove) {
            setmotXZ(xt * motion, zt * motion);
        }
    }

    public static void smartstrafe() {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = mc.player.getYaw();
        if (isb) {
            startfloat -= 180.0F;
        }

        boolean willmove = (isb || isf) && (!isb || !isf);
        if (!willmove) {
            if (isl) {
                startfloat -= 90.0F;
            }

            if (isr) {
                startfloat += 90.0F;
            }
        } else if (startfloat == mc.player.getYaw()) {
            if (isl) {
                startfloat -= 45.0F;
            }

            if (isr) {
                startfloat += 45.0F;
            }
        } else {
            if (isl) {
                startfloat += 45.0F;
            }

            if (isr) {
                startfloat -= 45.0F;
            }
        }

        double motion = getspeed2();
        if (!willmove) {
            willmove = (isl || isr) && (!isl || !isr);
        }

        if (YawAimNeedChange()) {
            startfloat = getCurrMoveAngle();
        }

        double yawt = Math.toRadians((double)startfloat);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (willmove) {
            setmotXZ(xt * motion, zt * motion);
        }
    }

    public static void ssmartstrafe(double motion) {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = mc.player.getYaw();
        if (isb) {
            startfloat -= 180.0F;
        }

        boolean willmove = (isb || isf) && (!isb || !isf);
        if (!willmove) {
            if (isl) {
                startfloat -= 90.0F;
            }

            if (isr) {
                startfloat += 90.0F;
            }
        } else if (startfloat == mc.player.getYaw()) {
            if (isl) {
                startfloat -= 45.0F;
            }

            if (isr) {
                startfloat += 45.0F;
            }
        } else {
            if (isl) {
                startfloat += 45.0F;
            }

            if (isr) {
                startfloat -= 45.0F;
            }
        }

        if (!willmove) {
            willmove = (isl || isr) && (!isl || !isr);
        }

        if (YawAimNeedChange()) {
            startfloat = getCurrMoveAngle();
        }

        double yawt = Math.toRadians((double)startfloat);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (willmove) {
            setmotXZ(xt * motion, zt * motion);
        } else {
            stop2();
        }
    }

    public static void ssmartstrafe() {
        boolean isr = isRightDown();
        boolean isl = isLeftDown();
        boolean isf = isForDown();
        boolean isb = isBackDown();
        float startfloat = mc.player.getYaw();
        if (isb) {
            startfloat -= 180.0F;
        }

        boolean willmove = (isb || isf) && (!isb || !isf);
        if (!willmove) {
            if (isl) {
                startfloat -= 90.0F;
            }

            if (isr) {
                startfloat += 90.0F;
            }
        } else if (startfloat == mc.player.getYaw()) {
            if (isl) {
                startfloat -= 45.0F;
            }

            if (isr) {
                startfloat += 45.0F;
            }
        } else {
            if (isl) {
                startfloat += 45.0F;
            }

            if (isr) {
                startfloat -= 45.0F;
            }
        }

        if (!willmove) {
            willmove = (isl || isr) && (!isl || !isr);
        }

        if (YawAimNeedChange()) {
            startfloat = getCurrMoveAngle();
        }

        double yawt = Math.toRadians((double)startfloat);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (willmove) {
            double motion = getspeed2();
            setmotXZ(xt * motion, zt * motion);
        } else {
            stop2();
        }
    }

    public static boolean checkhoping() {
        if (!Client.instance.featureManager.getModuleByClass(Speed.class).getState()) {
            isHoping = false;
            return false;
        } else {
            String var0 = Speed.Mode.getCurrentMode();
            switch (var0) {
                case "Matrix":
                    if (Speed.MatrixMode.getCurrentMode().toLowerCase().contains("hop")) {
                        isHoping = true;
                        return true;
                    }
                    break;
                case "Grim":
                    if (Speed.GrimMode.getCurrentMode().toLowerCase().contains("hop")) {
                        isHoping = true;
                        return true;
                    }
                    break;
                case "Polar":
                    if (Speed.PolarMode.getCurrentMode().toLowerCase().contains("hop")) {
                        isHoping = true;
                        return true;
                    }
            }

            isHoping = false;
            return false;
        }
    }

    static boolean isForDown() {
        return weirdscreen() ? false : mc.options.forwardKey.isPressed();
    }

    static boolean isBackDown() {
        return weirdscreen() ? false : mc.options.backKey.isPressed();
    }

    static boolean isLeftDown() {
        return weirdscreen() ? false : mc.options.leftKey.isPressed();
    }

    static boolean isRightDown() {
        return weirdscreen() ? false : mc.options.rightKey.isPressed();
    }

    static boolean weirdscreen() {
        return mc.currentScreen instanceof ChatScreen || mc.currentScreen instanceof SignEditScreen;
    }
}
