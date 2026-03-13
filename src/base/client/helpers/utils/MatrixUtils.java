package base.client.helpers.utils;

import java.nio.FloatBuffer;
import java.util.Arrays;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;

public class MatrixUtils {
    private static final FloatBuffer MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer CAMERA_TRANSFORM_BUFFER = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer PROJECTION_BUFFER = BufferUtils.createFloatBuffer(16);
    private static final float[] CAMERA_TRANSFORM_DATA = new float[16];
    private static final float[] PROJECTION_MATRIX_DATA = new float[16];

    public MatrixUtils() {
    }

    public static void getCameraAndProjectionMatrices(Matrix4f projectionMatrix, Matrix4f viewMatrix, float[] cameraTransformOut, float[] projectionOut) {
        PROJECTION_BUFFER.clear();
        projectionMatrix.get(PROJECTION_BUFFER);
        transposeMatrix(PROJECTION_BUFFER);
        PROJECTION_BUFFER.get(projectionOut);
        CAMERA_TRANSFORM_BUFFER.clear();
        viewMatrix.get(CAMERA_TRANSFORM_BUFFER);
        transposeMatrix(CAMERA_TRANSFORM_BUFFER);
        CAMERA_TRANSFORM_BUFFER.get(cameraTransformOut);
        float frontX = cameraTransformOut[8];
        float frontY = cameraTransformOut[9];
        float frontZ = cameraTransformOut[10];
        float length = (float)Math.sqrt((double)(frontX * frontX + frontY * frontY + frontZ * frontZ));
        if (length < 1.0E-4F) {
            Arrays.fill(cameraTransformOut, 0.0F);
            cameraTransformOut[0] = cameraTransformOut[5] = cameraTransformOut[10] = cameraTransformOut[15] = 1.0F;
        }
    }

    private static void transposeMatrix(FloatBuffer m) {
        float m00 = m.get(0);
        float m01 = m.get(1);
        float m02 = m.get(2);
        float m03 = m.get(3);
        float m10 = m.get(4);
        float m11 = m.get(5);
        float m12 = m.get(6);
        float m13 = m.get(7);
        float m20 = m.get(8);
        float m21 = m.get(9);
        float m22 = m.get(10);
        float m23 = m.get(11);
        float m30 = m.get(12);
        float m31 = m.get(13);
        float m32 = m.get(14);
        float m33 = m.get(15);
        m.put(0, m00);
        m.put(1, m10);
        m.put(2, m20);
        m.put(3, m30);
        m.put(4, m01);
        m.put(5, m11);
        m.put(6, m21);
        m.put(7, m31);
        m.put(8, m02);
        m.put(9, m12);
        m.put(10, m22);
        m.put(11, m32);
        m.put(12, m03);
        m.put(13, m13);
        m.put(14, m23);
        m.put(15, m33);
    }
}
