package base.client.event.events.impl.input;

import base.client.event.events.Event;

public class EventKeyPress implements Event {
    private int key;
    private int scancode;

    public int getScancode() {
        return this.scancode;
    }

    public void setScancode(int scancode) {
        this.scancode = scancode;
    }

    public EventKeyPress(int key) {
        this.key = key;
    }

    public int getKey() {
        return this.key;
    }

    public void setKey(int key) {
        this.key = key;
    }
}
