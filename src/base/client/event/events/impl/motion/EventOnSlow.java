package base.client.event.events.impl.motion;

import base.client.event.events.Event;

public class EventOnSlow implements Event {
    public float mult;

    public EventOnSlow(float mult) {
        this.mult = mult;
    }
}
