package base.client.helpers.utils;

public class TimerHelper {
    public long lastMS = System.currentTimeMillis();

    public long getLastMS() {
        return this.lastMS;
    }

    public void setLastMS(long lastMS) {
        this.lastMS = lastMS;
    }

    public TimerHelper() {
    }

    public void reset() {
        this.lastMS = System.currentTimeMillis();
    }

    public boolean hasTimeElapsed(long time, boolean reset) {
        if (System.currentTimeMillis() - this.lastMS > time) {
            if (reset) {
                this.lastMS = System.currentTimeMillis();
            }

            return true;
        } else {
            return false;
        }
    }

    public void setMs(long ms) {
        this.lastMS = System.nanoTime() - ms * 1000000L;
    }

    public boolean hasReached(float milliseconds) {
        return (float)(System.currentTimeMillis() - this.lastMS) > milliseconds;
    }

    public long getTime() {
        return System.currentTimeMillis() - this.lastMS;
    }
}
