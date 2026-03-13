package base.client.effekseer.api;

import Effekseer.swig.EffekseerManagerCore;
import java.io.Closeable;
import java.nio.FloatBuffer;
import org.joml.Matrix4f;

public class EffekseerManager implements Closeable {
    private static final ThreadLocal<float[]> MATRIX_BUFFER = ThreadLocal.withInitial(() -> new float[16]);
    private final EffekseerManagerCore impl;

    public EffekseerManager() {
        this(new EffekseerManagerCore());
    }

    public boolean init(int maxSprites, boolean srgb) {
        return this.impl.Initialize(maxSprites, srgb);
    }

    public boolean init(int maxSprites) {
        return this.impl.Initialize(maxSprites);
    }

    public void update(float delta) {
        this.impl.Update(delta);
    }

    public void startUpdate() {
        this.impl.BeginUpdate();
    }

    public void endUpdate() {
        this.impl.EndUpdate();
    }

    @Override
    public void close() {
        this.impl.delete();
    }

    public ParticleEmitter createParticle(EffekseerEffect effect) {
        int handle = this.impl.Play(effect.getImpl());
        return new ParticleEmitter(handle, this);
    }

    public void stopAllEffects() {
        this.impl.StopAllEffects();
    }

    public void draw() {
        this.drawBack();
        this.drawFront();
    }

    public void drawBack() {
        this.impl.DrawBack();
    }

    public void drawFront() {
        this.impl.DrawFront();
    }

    public void setViewport(int width, int height) {
        this.impl.SetViewProjectionMatrixWithSimpleWindow(width, height);
    }

    public void setupWorkerThreads(int count) {
        this.impl.LaunchWorkerThreads(count);
    }

    public void setCameraMatrix(float[] m) {
        this.impl.SetCameraMatrix(m[0], m[1], m[2], m[3], m[4], m[5], m[6], m[7], m[8], m[9], m[10], m[11], m[12], m[13], m[14], m[15]);
    }

    public void setCameraMatrix(Matrix4f m) {
        FloatBuffer buffer = FloatBuffer.wrap(MATRIX_BUFFER.get());
        m.get(buffer);
        this.setCameraMatrix(buffer);
    }

    public void setCameraMatrix(FloatBuffer buf) {
        this.impl
            .SetCameraMatrix(
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get()
            );
    }

    public void setProjectionMatrix(Matrix4f m) {
        FloatBuffer buffer = FloatBuffer.wrap(MATRIX_BUFFER.get());
        m.get(buffer);
        this.setProjectionMatrix(buffer);
    }

    public void setProjectionMatrix(FloatBuffer buf) {
        this.impl
            .SetProjectionMatrix(
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get(),
                buf.get()
            );
    }

    public void setProjectionMatrix(float[] m) {
        this.impl.SetProjectionMatrix(m[0], m[1], m[2], m[3], m[4], m[5], m[6], m[7], m[8], m[9], m[10], m[11], m[12], m[13], m[14], m[15]);
    }

    public final EffekseerManagerCore getImpl() {
        return this.impl;
    }

    public EffekseerManager(EffekseerManagerCore impl) {
        this.impl = impl;
    }

    public void setCameraParameter(float frontX, float frontY, float frontZ, float posX, float posY, float posZ) {
        this.impl.SetCameraParameter(frontX, frontY, frontZ, posX, posY, posZ);
    }
}
