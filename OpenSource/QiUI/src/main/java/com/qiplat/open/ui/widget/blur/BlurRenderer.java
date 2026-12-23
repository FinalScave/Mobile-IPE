package com.qiplat.open.ui.widget.blur;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.view.View;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class BlurRenderer implements GLSurfaceView.Renderer {
    DebugListener debugListener = null;
    private int mCOORDINATES_PER_VERTEX = 3; // number of coords
    private int mVertexOffset = mCOORDINATES_PER_VERTEX * 4; // (x,y,z) vertex per 4 bytes
    private FloatBuffer mVertexBuffer;
    private ShortBuffer mIndicesBuffer;
    private short[] mIndices = {0, 1, 2, 0, 2, 3};
    private float[] mSquareCoords = {
            -1.0f, 1.0f,  // top left
            -1.0f, -1.0f, // bottom left
            1.0f, -1.0f,  // bottom right
            1.0f, 1.0f,   // top right
    };
    private String mVertexShaderCode =
            "attribute vec4 position;" +
                    "void main() {" +
                    "gl_Position = position;" +
                    "}";
    float mWidth = 1f;
    float mHeight = 1f;
    private GaussianBlur gaussianBlur;

    public BlurRenderer(View targetView) {
        gaussianBlur = new GaussianBlur(targetView);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(1.0f, 0.0f, 0.0f, 1.0f);

        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(mSquareCoords.length * 4);
        byteBuffer.order(ByteOrder.nativeOrder());
        mVertexBuffer = byteBuffer.asFloatBuffer();
        mVertexBuffer.put(mSquareCoords);
        mVertexBuffer.position(0);

        ByteBuffer drawByteBuffer = ByteBuffer.allocateDirect(mIndices.length * 2);
        drawByteBuffer.order(ByteOrder.nativeOrder());
        mIndicesBuffer = drawByteBuffer.asShortBuffer();
        mIndicesBuffer.put(mIndices);
        mIndicesBuffer.position(0);

        gaussianBlur.create(
                mVertexBuffer,
                mIndicesBuffer,
                mVertexShaderCode
        );
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        mWidth = width;
        mHeight = height;

        gaussianBlur.layout(width, height);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long start = System.currentTimeMillis();
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        gaussianBlur.draw();
        if (debugListener != null) {
            debugListener.drawFinished(System.currentTimeMillis() - start);
        }
    }

    public void release() {
        gaussianBlur.clean();
    }

    public interface DebugListener {
        void drawFinished(long timeMs);
    }
}
