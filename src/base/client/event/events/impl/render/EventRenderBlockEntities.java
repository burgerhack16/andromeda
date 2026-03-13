package base.client.event.events.impl.render;

import base.client.event.events.Event;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;

public class EventRenderBlockEntities implements Event {
    Camera camera;
    float partial;
    MatrixStack poseStack;
    Immediate bufferSource;

    public Camera getCamera() {
        return this.camera;
    }

    public float getPartial() {
        return this.partial;
    }

    public MatrixStack getPoseStack() {
        return this.poseStack;
    }

    public Immediate getBufferSource() {
        return this.bufferSource;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }

    public void setPartial(float partial) {
        this.partial = partial;
    }

    public void setPoseStack(MatrixStack poseStack) {
        this.poseStack = poseStack;
    }

    public void setBufferSource(Immediate bufferSource) {
        this.bufferSource = bufferSource;
    }

    public EventRenderBlockEntities(Camera camera, float partial, MatrixStack poseStack, Immediate bufferSource) {
        this.camera = camera;
        this.partial = partial;
        this.poseStack = poseStack;
        this.bufferSource = bufferSource;
    }
}
