package base.client.event.events.impl.input;

import base.client.event.events.Event;

public class EventMoveInput implements Event {
    public boolean forward = false;
    public boolean backward = false;
    public boolean left = false;
    public boolean right = false;
    public boolean jump = false;
    public boolean sneak = false;
    public boolean sprint = false;

    public void setfor(float val) {
        if (val > 0.0F) {
            this.forward = true;
            this.backward = false;
        } else if (val < 0.0F) {
            this.forward = false;
            this.backward = true;
        } else {
            this.forward = false;
            this.backward = false;
        }
    }

    public void setstrafe(float val) {
        if (val > 0.0F) {
            this.right = true;
            this.left = false;
        } else if (val < 0.0F) {
            this.right = false;
            this.left = true;
        } else {
            this.right = false;
            this.left = false;
        }
    }

    public float getstrafe() {
        float str = 0.0F;
        if (this.left) {
            str--;
        }

        if (this.right) {
            str++;
        }

        return str;
    }

    public float getfor() {
        float forv = 0.0F;
        if (this.backward) {
            forv--;
        }

        if (this.forward) {
            forv++;
        }

        return forv;
    }

    public boolean isForward() {
        return this.forward;
    }

    public boolean isBackward() {
        return this.backward;
    }

    public boolean isLeft() {
        return this.left;
    }

    public boolean isRight() {
        return this.right;
    }

    public boolean isJump() {
        return this.jump;
    }

    public boolean isSneak() {
        return this.sneak;
    }

    public boolean isSprint() {
        return this.sprint;
    }

    public void setForward(boolean forward) {
        this.forward = forward;
    }

    public void setBackward(boolean backward) {
        this.backward = backward;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }

    public void setRight(boolean right) {
        this.right = right;
    }

    public void setJump(boolean jump) {
        this.jump = jump;
    }

    public void setSneak(boolean sneak) {
        this.sneak = sneak;
    }

    public void setSprint(boolean sprint) {
        this.sprint = sprint;
    }

    public EventMoveInput(boolean forward, boolean backward, boolean left, boolean right, boolean jump, boolean sneak, boolean sprint) {
        this.forward = forward;
        this.backward = backward;
        this.left = left;
        this.right = right;
        this.jump = jump;
        this.sneak = sneak;
        this.sprint = sprint;
    }
}
