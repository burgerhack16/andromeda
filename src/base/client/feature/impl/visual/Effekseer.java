package base.client.feature.impl.visual;

import base.client.Client;
import base.client.effekseer.api.EffekseerManager;
import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRender3D;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.helpers.utils.MatrixUtils;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Effekseer extends Module {
    private EffekseerManager manager;
    private final float[] CAMERA_TRANSFORM_DATA = new float[16];
    private final float[] PROJECTION_MATRIX_DATA = new float[16];
    private static long lastDrawTime = 0L;

    public Effekseer() {
        super("Effekseer", "\u041e\u0442\u043e\u0431\u0440\u0430\u0436\u0430\u0435\u0442 \u0434\u0430", Type.Visuals);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.player != null && mc.world != null && this.manager != null) {
            Camera camera = event.getCamera();
            Vec3d cameraPos = camera.getPos();
            Matrix4f projection = event.getProjection();
            Matrix4f viewMatrix = event.getMatrix4fcamera();
            MatrixUtils.getCameraAndProjectionMatrices(projection, viewMatrix, this.CAMERA_TRANSFORM_DATA, this.PROJECTION_MATRIX_DATA);
            this.manager.setViewport(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
            this.manager.setCameraMatrix(this.CAMERA_TRANSFORM_DATA);
            this.manager.setProjectionMatrix(this.PROJECTION_MATRIX_DATA);
            Vector3f lookVec = camera.getHorizontalPlane();
            this.manager
                .setCameraParameter(lookVec.x, lookVec.y, lookVec.z, (float)cameraPos.x, (float)cameraPos.y, (float)cameraPos.z);
            this.manager.update(60.0F * getDeltaTime());
            this.manager.draw();
        }
    }

    @Override
    public void onEnable() {
        this.manager = new EffekseerManager(Client.loadNatives.getEffekseerManagerCore());
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    private static float getDeltaTime() {
        long last = lastDrawTime;
        if (last == 0L) {
            lastDrawTime = System.nanoTime();
            return 0.016666668F;
        } else {
            long now = System.nanoTime();
            lastDrawTime = now;
            return (float)((double)(now - last) * 1.0E-9);
        }
    }
}
