package base.client.event.events.impl.motion;

import base.client.event.events.Event;

public class EventOnMove implements Event {
    float yaw;
    float speed;

    public float getYaw() {
        return this.yaw;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public EventOnMove(float yaw, float speed) {
        this.yaw = yaw;
        this.speed = speed;
    }
}
