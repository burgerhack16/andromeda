package base.client.event.events.impl.render;

import base.client.event.events.Event;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class EventRender3D implements Event {
    Camera camera;
    float partial;
    Matrix4f matrix4fcamera;
    Matrix4f projection;
    Vector4f vector4f;

    public Camera getCamera() {
        return this.camera;
    }

    public float getPartial() {
        return this.partial;
    }

    public Matrix4f getMatrix4fcamera() {
        return this.matrix4fcamera;
    }

    public Matrix4f getProjection() {
        return this.projection;
    }

    public Vector4f getVector4f() {
        return this.vector4f;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }

    public void setPartial(float partial) {
        this.partial = partial;
    }

    public void setMatrix4fcamera(Matrix4f matrix4fcamera) {
        this.matrix4fcamera = matrix4fcamera;
    }

    public void setProjection(Matrix4f projection) {
        this.projection = projection;
    }

    public void setVector4f(Vector4f vector4f) {
        this.vector4f = vector4f;
    }

    public EventRender3D(Camera camera, float partial, Matrix4f matrix4fcamera, Matrix4f projection, Vector4f vector4f) {
        this.camera = camera;
        this.partial = partial;
        this.matrix4fcamera = matrix4fcamera;
        this.projection = projection;
        this.vector4f = vector4f;
    }
}
