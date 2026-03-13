package base.client.helpers.impl.render;

import base.client.helpers.impl.render.render3d.RenderPresets;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

public class RectHelper {
    public static long delta = 0L;

    public RectHelper() {
    }

    public static void drawRect(DrawContext context, double left, double top, double right, double bottom, int color) {
        context.fill((int)left, (int)top, (int)right, (int)bottom, color);
    }

    public static void drawBox(
        MatrixStack matrices,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        float red,
        float green,
        float blue,
        float alpha,
        float lineWidth
    ) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Vec3d cameraPos = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        VertexConsumer buffer = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers().getBuffer(RenderPresets.TWLines);
        float x1 = (float)(minX - cameraPos.x);
        float y1 = (float)(minY - cameraPos.y);
        float z1 = (float)(minZ - cameraPos.z);
        float x2 = (float)(maxX - cameraPos.x);
        float y2 = (float)(maxY - cameraPos.y);
        float z2 = (float)(maxZ - cameraPos.z);
        buffer.vertex(matrix, x1, y1, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y1, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y1, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y1, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y1, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y1, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y1, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y1, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y2, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y2, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y2, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y2, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y2, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y2, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y2, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y2, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y1, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y2, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y1, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y2, z1).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y1, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x2, y2, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y1, z2).color(red, green, blue, alpha);
        buffer.vertex(matrix, x1, y2, z2).color(red, green, blue, alpha);
    }
}
