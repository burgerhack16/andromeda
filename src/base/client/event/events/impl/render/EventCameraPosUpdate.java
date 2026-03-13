package base.client.event.events.impl.render;

import base.client.event.events.Cancellable;
import net.minecraft.util.math.Vec3d;

public class EventCameraPosUpdate extends Cancellable {
    Vec3d position;

    public Vec3d getPosition() {
        return this.position;
    }

    public void setPosition(Vec3d position) {
        this.position = position;
    }

    public EventCameraPosUpdate(Vec3d position) {
        this.position = position;
    }
}
