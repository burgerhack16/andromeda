package base.client.helpers.utils;

public class EntityPoint {
    final double posX;
    final double posY;
    final double posZ;
    final double motX;
    final double motY;
    final double motZ;
    final float rotYaw;
    final float rotPitch;
    final boolean onground;
    long lastMs = 0L;

    public long getLastMs() {
        return this.lastMs;
    }

    public double getPosX() {
        return this.posX;
    }

    public double getPosY() {
        return this.posY;
    }

    public double getPosZ() {
        return this.posZ;
    }

    public float getRotYaw() {
        return this.rotYaw;
    }

    public float getRotPitch() {
        return this.rotPitch;
    }

    public boolean isOnground() {
        return this.onground;
    }

    public double getMotX() {
        return this.motX;
    }

    public double getMotY() {
        return this.motY;
    }

    public double getMotZ() {
        return this.motZ;
    }

    public EntityPoint(
        double posX, double posY, double posZ, double motX, double motY, double motZ, float rotYaw, float rotPitch, boolean onground, long lastMs
    ) {
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.motX = motX;
        this.motY = motY;
        this.motZ = motZ;
        this.rotYaw = rotYaw;
        this.rotPitch = rotPitch;
        this.onground = onground;
        this.lastMs = lastMs;
    }
}
