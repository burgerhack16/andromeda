package base.client.event.events.impl.input;

import base.client.event.events.callables.EventCancellable;

public class EventSprint extends EventCancellable {
    boolean sprint;

    public boolean isSprint() {
        return this.sprint;
    }

    public void setSprint(boolean sprint) {
        this.sprint = sprint;
    }

    public EventSprint(boolean sprint) {
        this.sprint = sprint;
    }
}
