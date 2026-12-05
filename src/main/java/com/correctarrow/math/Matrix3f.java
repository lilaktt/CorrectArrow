//#if MC < 1.19.3
package com.correctarrow.math;

public final class Matrix3f {
    private final com.mojang.math.Matrix3f value;

    public Matrix3f(com.mojang.math.Matrix3f source) {
        this.value = source.copy();
    }

    public void storeInto(com.mojang.math.Matrix3f target) {
        target.load(value);
    }
}
//#endif
