package base.client.event.events.impl.motion;

import base.client.event.events.callables.EventCancellable;

public class EventOnJump extends EventCancellable {
    float yaw;

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public EventOnJump(float yaw) {
        this.yaw = yaw;
    }
}
