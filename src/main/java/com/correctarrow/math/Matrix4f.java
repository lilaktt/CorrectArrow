//#if MC < 1.19.3
package com.correctarrow.math;

import java.nio.FloatBuffer;

public final class Matrix4f {
    private final float[] m = new float[16];

    public Matrix4f() {
        m[0] = 1;
        m[5] = 1;
        m[10] = 1;
        m[15] = 1;
    }

    public Matrix4f(Matrix4f source) {
        set(source);
    }

    public Matrix4f(com.mojang.math.Matrix4f source) {
        FloatBuffer buffer = FloatBuffer.allocate(16);
        source.store(buffer);
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                m[row * 4 + col] = buffer.get(col * 4 + row);
            }
        }
    }

    public void storeInto(com.mojang.math.Matrix4f target) {
        FloatBuffer buffer = FloatBuffer.allocate(16);
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                buffer.put(col * 4 + row, m[row * 4 + col]);
            }
        }
        target.load(buffer);
    }

    public Matrix4f set(Matrix4f source) {
        System.arraycopy(source.m, 0, m, 0, 16);
        return this;
    }

    public Matrix4f mul(com.mojang.math.Matrix4f right) {
        return mul(new Matrix4f(right));
    }

    public Matrix4f mul(Matrix4f right) {
        float[] a = m.clone();
        float[] b = right.m;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                m[row * 4 + col] = a[row * 4] * b[col] + a[row * 4 + 1] * b[4 + col]
                        + a[row * 4 + 2] * b[8 + col] + a[row * 4 + 3] * b[12 + col];
            }
        }
        return this;
    }

    public Matrix4f translate(float x, float y, float z) {
        for (int row = 0; row < 4; row++) {
            m[row * 4 + 3] += m[row * 4] * x + m[row * 4 + 1] * y + m[row * 4 + 2] * z;
        }
        return this;
    }

    public Matrix4f rotate(Quaternionf rotation) {
        float[] r = rotation.r;
        for (int row = 0; row < 4; row++) {
            float a0 = m[row * 4];
            float a1 = m[row * 4 + 1];
            float a2 = m[row * 4 + 2];
            for (int col = 0; col < 3; col++) {
                m[row * 4 + col] = a0 * r[col] + a1 * r[3 + col] + a2 * r[6 + col];
            }
        }
        return this;
    }

    public Matrix4f scale(float x, float y, float z) {
        for (int row = 0; row < 4; row++) {
            m[row * 4] *= x;
            m[row * 4 + 1] *= y;
            m[row * 4 + 2] *= z;
        }
        return this;
    }

    public Vector3f transformPosition(Vector3f v, Vector3f dest) {
        float x = v.x;
        float y = v.y;
        float z = v.z;
        return dest.set(m[0] * x + m[1] * y + m[2] * z + m[3],
                m[4] * x + m[5] * y + m[6] * z + m[7],
                m[8] * x + m[9] * y + m[10] * z + m[11]);
    }

    public Vector3f transformDirection(Vector3f v, Vector3f dest) {
        float x = v.x;
        float y = v.y;
        float z = v.z;
        return dest.set(m[0] * x + m[1] * y + m[2] * z,
                m[4] * x + m[5] * y + m[6] * z,
                m[8] * x + m[9] * y + m[10] * z);
    }

    public Matrix4f invert(Matrix4f dest) {
        return dest.set(this).invert();
    }

    public Matrix4f invert() {
        float[] a = m;
        float[] inv = new float[16];
        inv[0] = a[5] * a[10] * a[15] - a[5] * a[11] * a[14] - a[9] * a[6] * a[15] + a[9] * a[7] * a[14] + a[13] * a[6] * a[11] - a[13] * a[7] * a[10];
        inv[4] = -a[4] * a[10] * a[15] + a[4] * a[11] * a[14] + a[8] * a[6] * a[15] - a[8] * a[7] * a[14] - a[12] * a[6] * a[11] + a[12] * a[7] * a[10];
        inv[8] = a[4] * a[9] * a[15] - a[4] * a[11] * a[13] - a[8] * a[5] * a[15] + a[8] * a[7] * a[13] + a[12] * a[5] * a[11] - a[12] * a[7] * a[9];
        inv[12] = -a[4] * a[9] * a[14] + a[4] * a[10] * a[13] + a[8] * a[5] * a[14] - a[8] * a[6] * a[13] - a[12] * a[5] * a[10] + a[12] * a[6] * a[9];
        inv[1] = -a[1] * a[10] * a[15] + a[1] * a[11] * a[14] + a[9] * a[2] * a[15] - a[9] * a[3] * a[14] - a[13] * a[2] * a[11] + a[13] * a[3] * a[10];
        inv[5] = a[0] * a[10] * a[15] - a[0] * a[11] * a[14] - a[8] * a[2] * a[15] + a[8] * a[3] * a[14] + a[12] * a[2] * a[11] - a[12] * a[3] * a[10];
        inv[9] = -a[0] * a[9] * a[15] + a[0] * a[11] * a[13] + a[8] * a[1] * a[15] - a[8] * a[3] * a[13] - a[12] * a[1] * a[11] + a[12] * a[3] * a[9];
        inv[13] = a[0] * a[9] * a[14] - a[0] * a[10] * a[13] - a[8] * a[1] * a[14] + a[8] * a[2] * a[13] + a[12] * a[1] * a[10] - a[12] * a[2] * a[9];
        inv[2] = a[1] * a[6] * a[15] - a[1] * a[7] * a[14] - a[5] * a[2] * a[15] + a[5] * a[3] * a[14] + a[13] * a[2] * a[7] - a[13] * a[3] * a[6];
        inv[6] = -a[0] * a[6] * a[15] + a[0] * a[7] * a[14] + a[4] * a[2] * a[15] - a[4] * a[3] * a[14] - a[12] * a[2] * a[7] + a[12] * a[3] * a[6];
        inv[10] = a[0] * a[5] * a[15] - a[0] * a[7] * a[13] - a[4] * a[1] * a[15] + a[4] * a[3] * a[13] + a[12] * a[1] * a[7] - a[12] * a[3] * a[5];
        inv[14] = -a[0] * a[5] * a[14] + a[0] * a[6] * a[13] + a[4] * a[1] * a[14] - a[4] * a[2] * a[13] - a[12] * a[1] * a[6] + a[12] * a[2] * a[5];
        inv[3] = -a[1] * a[6] * a[11] + a[1] * a[7] * a[10] + a[5] * a[2] * a[11] - a[5] * a[3] * a[10] - a[9] * a[2] * a[7] + a[9] * a[3] * a[6];
        inv[7] = a[0] * a[6] * a[11] - a[0] * a[7] * a[10] - a[4] * a[2] * a[11] + a[4] * a[3] * a[10] + a[8] * a[2] * a[7] - a[8] * a[3] * a[6];
        inv[11] = -a[0] * a[5] * a[11] + a[0] * a[7] * a[9] + a[4] * a[1] * a[11] - a[4] * a[3] * a[9] - a[8] * a[1] * a[7] + a[8] * a[3] * a[5];
        inv[15] = a[0] * a[5] * a[10] - a[0] * a[6] * a[9] - a[4] * a[1] * a[10] + a[4] * a[2] * a[9] + a[8] * a[1] * a[6] - a[8] * a[2] * a[5];
        float det = a[0] * inv[0] + a[1] * inv[4] + a[2] * inv[8] + a[3] * inv[12];
        float scale = det == 0.0F ? 0.0F : 1.0F / det;
        for (int i = 0; i < 16; i++) {
            m[i] = inv[i] * scale;
        }
        return this;
    }
}
//#endif
