package base.client.helpers.utils;

import base.client.event.EventManager;
import base.client.event.EventTarget;
import base.client.event.events.impl.render.EventRenderWorld;
import base.client.helpers.Helper;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

public final class WorldToScreenUtil implements Helper {
    public static final WorldToScreenUtil INSTANCE = new WorldToScreenUtil();
    private static Matrix4f matrix4f;
    private static Matrix4f projectionMatrix;

    private WorldToScreenUtil() {
        EventManager.register(this);
    }

    public static Vector2f calculateScreenPos(Vec3d pos) {
        pos = pos.subtract(mc.gameRenderer.getCamera().getPos());
        Vector3f transformedPos = new Matrix4f(projectionMatrix)
            .mul(matrix4f)
            .transformProject((float)pos.x, (float)pos.y, (float)pos.z, new Vector3f());
        Vector3f screenPos = transformedPos.mul(1.0F, -1.0F, 1.0F).add(1.0F, 1.0F, 0.0F);
        screenPos = screenPos.mul((float)mc.getFramebuffer().viewportWidth * 0.5F, (float)mc.getFramebuffer().viewportHeight * 0.5F, 1.0F)
            .div((float)mc.getWindow().getScaleFactor(), (float)mc.getWindow().getScaleFactor(), 1.0F);
        return transformedPos.z < 1.0F ? new Vector2f(screenPos.x, screenPos.y) : null;
    }

    @EventTarget
    public void onRenderWorld(EventRenderWorld event) {
        matrix4f = new Matrix4f(event.matrixStack().peek().getPositionMatrix());
        projectionMatrix = RenderSystem.getTextureMatrix();
    }
}
