package base.client.helpers.utils;

public class StopWatch {
    long lastTime;

    public StopWatch() {
        this.reset();
    }

    public long reached() {
        return System.currentTimeMillis() - this.lastTime;
    }

    public boolean reached(long time) {
        return this.reached() >= time;
    }

    public void reset() {
        this.lastTime = System.currentTimeMillis();
    }
}
