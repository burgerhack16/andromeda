package base.client.helpers.impl.rotation;

import base.client.helpers.utils.ACUtil;
import net.minecraft.util.math.MathHelper;

public class Rotation {
    public static final Rotation ZERO = new Rotation(0.0F, 0.0F);
    float x;
    float y;

    public Rotation(Rotation src) {
        this.x = src.x;
        this.y = src.y;
    }

    public Rotation addRotation(Rotation rotation) {
        return new Rotation(this.x + rotation.x, this.y + rotation.y);
    }

    public Rotation subtractRotation(Rotation rotation) {
        return new Rotation(this.x - rotation.x, this.y - rotation.y);
    }

    @Override
    public String toString() {
        return this.x + " " + this.y;
    }

    public Rotation fixed(Rotation lastRotation) {
        float gcd = ACUtil.getMouseGCD();
        Rotation diff = new Rotation(MathHelper.wrapDegrees(this.getX() - lastRotation.getX()), MathHelper.wrapDegrees(this.getY() - lastRotation.getY()));
        diff.setX((float)Math.round(diff.getX() * gcd) / gcd);
        diff.setY((float)Math.round(diff.getY() * gcd) / gcd);
        return lastRotation.addRotation(diff);
    }

    public Rotation plusRotation(Rotation rotation) {
        return new Rotation(MathHelper.wrapDegrees(this.getX() + rotation.getX()), MathHelper.clamp(this.getY() + rotation.getY(), -90.0F, 90.0F));
    }

    public Rotation plusRotation(Rotation rotation, boolean fix360check) {
        return !fix360check
            ? this.plusRotation(rotation)
            : new Rotation(this.getX() + rotation.getX(), MathHelper.clamp(this.getY() + rotation.getY(), -90.0F, 90.0F));
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public Rotation(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
