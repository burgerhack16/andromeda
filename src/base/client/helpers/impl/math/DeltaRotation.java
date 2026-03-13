package base.client.helpers.impl.math;

import base.client.helpers.impl.rotation.Rotation;
import base.client.helpers.utils.ACUtil;
import net.minecraft.util.math.MathHelper;

public class DeltaRotation extends Rotation {
    public DeltaRotation(float yaw, float pitch) {
        super(yaw, pitch);
    }

    public DeltaRotation(Rotation start, Rotation end) {
        super(MathHelper.wrapDegrees(end.getX() - start.getX()), end.getY() - start.getY());
    }

    public DeltaRotation plusYaw(float yaw) {
        return new DeltaRotation(MathHelper.wrapDegrees(this.getX() + yaw), this.getY());
    }

    public DeltaRotation plusPitch(float pitch) {
        return new DeltaRotation(this.getX(), MathHelper.clamp(this.getY() + pitch, -90.0F, 90.0F));
    }

    public DeltaRotation plusRotation(Rotation rotation) {
        return new DeltaRotation(MathHelper.wrapDegrees(this.getX() + rotation.getX()), MathHelper.clamp(this.getY() + rotation.getY(), -90.0F, 90.0F));
    }

    public DeltaRotation limit(float yaw, float pitch) {
        return new DeltaRotation(MathHelper.clamp(super.getX(), -yaw, yaw), MathHelper.clamp(super.getY(), -pitch, pitch));
    }

    public DeltaRotation multi(float yaw, float pitch) {
        return new DeltaRotation(super.getX() * yaw, super.getY() * pitch);
    }

    public DeltaRotation fix() {
        float gcd = ACUtil.getMouseGCD();
        return new DeltaRotation(MathematicHelper.round(this.getX(), gcd), MathematicHelper.round(this.getY(), gcd));
    }

    public void limitVoid(float yaw, float pitch) {
        super.setX(MathHelper.clamp(super.getX(), -yaw, yaw));
        super.setY(MathHelper.clamp(super.getY(), -pitch, pitch));
    }

    public void multiVoid(float yaw, float pitch) {
        super.setX(super.getX() * yaw);
        super.setY(super.getY() * pitch);
    }

    public void fixVoid() {
        float gcd = ACUtil.getMouseGCD();
        this.setX(MathematicHelper.round(this.getX(), gcd));
        this.setY(MathematicHelper.round(this.getY(), gcd));
    }
}
