package com.qiplat.open.ui.widget.blur;

import android.opengl.GLES20;

public final class GLUtil {
    /**
     * 加载OpenGL着色器
     * @param shaderType 着色器类型（顶点着色器/片元着色器）
     *                   {@link GLES20#GL_VERTEX_SHADER}, {@link GLES20#GL_FRAGMENT_SHADER}
     * @param shaderCode 着色器代码
     * @return 返回着色器ID
     */
    public static int loadShader(int shaderType, String shaderCode) {
        int shader = GLES20.glCreateShader(shaderType);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);
        return shader;
    }
}
