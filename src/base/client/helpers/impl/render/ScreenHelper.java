package base.client.helpers.impl.render;

import base.client.helpers.impl.math.MathematicHelper;
import net.minecraft.client.MinecraftClient;

public class ScreenHelper {
    private float x;
    private float y;
    private long lastMS;
    public static double frameTime = 0.0;

    public ScreenHelper(float x, float y) {
        this.x = x;
        this.y = y;
        this.lastMS = System.currentTimeMillis();
    }

    public static double animate(double target, double current, double speed) {
        boolean larger = target > current;
        if (speed < 0.0) {
            speed = 0.0;
        } else if (speed > 1.0) {
            speed = 1.0;
        }

        double dif = Math.max(target, current) - Math.min(target, current);
        double factor = dif * speed;
        if (factor < 0.1) {
            factor = 0.1;
        }

        if (larger) {
            current += factor;
        } else {
            current -= factor;
        }

        return current;
    }

    public static double progressiveAnimation(double now, double desired, double speed) {
        double dif = Math.abs(now - desired);
        int fps = MinecraftClient.getInstance().getCurrentFps();
        if (dif > 0.0) {
            double animationSpeed = MathematicHelper.round(Math.min(10.0, Math.max(0.05, 144.0 / (double)fps * (dif / 10.0) * speed)), 0.05);
            if (dif < animationSpeed) {
                animationSpeed = dif;
            }

            if (now < desired) {
                return now + animationSpeed;
            }

            if (now > desired) {
                return now - animationSpeed;
            }
        }

        return now;
    }

    public static double linearAnimation(double now, double desired, double speed) {
        double dif = Math.abs(now - desired);
        int fps = MinecraftClient.getInstance().getCurrentFps();
        if (dif > 0.0) {
            double animationSpeed = MathematicHelper.round(Math.min(10.0, Math.max(0.005, 144.0 / (double)fps * speed)), 0.005);
            if (dif != 0.0 && dif < animationSpeed) {
                animationSpeed = dif;
            }

            if (now < desired) {
                return now + animationSpeed;
            }

            if (now > desired) {
                return now - animationSpeed;
            }
        }

        return now;
    }

    public void interpolate(float targetX, float targetY, double speed) {
        long currentMS = System.currentTimeMillis();
        long delta = currentMS - this.lastMS;
        this.lastMS = currentMS;
        double deltaX = 0.0;
        double deltaY = 0.0;
        if (speed != 0.0) {
            deltaX = (double)(Math.abs(targetX - this.x) * 0.35F) / (10.0 / speed);
            deltaY = (double)(Math.abs(targetY - this.y) * 0.35F) / (10.0 / speed);
        }

        this.x = AnimationHelper.calculateCompensation(targetX, this.x, delta, deltaX);
        this.y = AnimationHelper.calculateCompensation(targetY, this.y, delta, deltaY);
    }

    public void calculateCompensation(float targetX, float targetY, float xSpeed, float ySpeed) {
        int deltaX = (int)(Math.abs(targetX - this.x) * xSpeed);
        int deltaY = (int)(Math.abs(targetY - this.y) * ySpeed);
        this.x = AnimationHelper.calculateCompensation(targetX, this.x, (long)frameTime, (double)deltaX);
        this.y = AnimationHelper.calculateCompensation(targetY, this.y, (long)frameTime, (double)deltaY);
    }

    public float getX() {
        return this.x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float y) {
        this.y = y;
    }
}
