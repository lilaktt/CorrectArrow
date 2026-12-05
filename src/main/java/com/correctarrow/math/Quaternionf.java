//#if MC < 1.19.3
package com.correctarrow.math;

public final class Quaternionf {
    final float[] r = {1, 0, 0, 0, 1, 0, 0, 0, 1};

    public Quaternionf rotationZYX(float angleZ, float angleY, float angleX) {
        float cz = (float) Math.cos(angleZ);
        float sz = (float) Math.sin(angleZ);
        float cy = (float) Math.cos(angleY);
        float sy = (float) Math.sin(angleY);
        float cx = (float) Math.cos(angleX);
        float sx = (float) Math.sin(angleX);
        r[0] = cz * cy;
        r[1] = cz * sy * sx - sz * cx;
        r[2] = cz * sy * cx + sz * sx;
        r[3] = sz * cy;
        r[4] = sz * sy * sx + cz * cx;
        r[5] = sz * sy * cx - cz * sx;
        r[6] = -sy;
        r[7] = cy * sx;
        r[8] = cy * cx;
        return this;
    }
}
//#endif
