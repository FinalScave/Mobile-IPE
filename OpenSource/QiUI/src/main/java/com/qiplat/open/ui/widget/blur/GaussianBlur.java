package com.qiplat.open.ui.widget.blur;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.util.Log;
import android.view.View;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

public class GaussianBlur {
    private final static String TAG = GaussianBlur.class.getSimpleName();

    int[] texture;
    float scaleFactor = 0.18f;

    private View mTargetView;

    private float mSWidth = 0f;
    private float mSHeight = 0f;

    private float mWidth = 0f;
    private float mHeight = 0f;

    private FloatBuffer mVertexBuffer;
    private ShortBuffer mIndicesBuffer;

    private int mVBlurProgram = 0;
    private int mHBlurProgram = 0;

    private Canvas mCanvas = new Canvas();

    private Bitmap mInputBitmap;

    private int[] mBlurHDepthBuffer;
    private int[] mBlurHFrameBuffer;
    private String mVBlurShaderCode =
            "precision mediump float;" +
                    "uniform vec2 u_res;" +
                    "uniform sampler2D u_tex;" +
                    "uniform float resFactor;" +
                    "float gauss(float inp, float aa, float stDevSQ) {" +
                    "return aa * exp(-(inp*inp)/stDevSQ);" +
                    "}" +
                    "vec2 downScale(float scale, vec2 inp) {" +
                    "vec2 scRes = u_res * scale;" +
                    "vec2 r = inp / scRes;" +
                    "return vec2(float(int(r.x))*scRes.x, float(int(r.y))*scRes.y);" +
                    "}" +
                    "void main () {" +
                    "float stDev = 8.0;" +
                    "float stDevSQ = 2.0 * stDev * stDev;" +
                    "float aa = 0.398 / stDev;" +
                    "vec2 crs = vec2(gl_FragCoord.x, u_res.y-gl_FragCoord.y);" +
                    "const float rad = 7.0;" +
                    "vec4 sum = vec4(0.0);" +
                    "float normDistSum = 0.0;" +
                    "float gt;" +
                    "for (float i = -rad; i <= rad;i++) {" +
                    "gt = gauss(i,aa,stDevSQ);" +
                    "normDistSum += gt;" +
                    "sum += texture2D(u_tex, vec2(crs.x,crs.y+i)/u_res * resFactor) * gt;" +
                    "}" +
                    "gl_FragColor = sum / vec4(normDistSum);" +
                    "}";

    private String mHBlurShaderCode =
            "precision mediump float;" +
                    "uniform vec2 u_res;" +
                    "uniform vec2 tex_res;" +
                    "uniform sampler2D u_tex;" +
                    "float gauss(float inp, float aa, float stDevSQ) {" +
                    "return aa * exp(-(inp*inp)/stDevSQ);" +
                    "}" +
                    "void main () {" +
                    "float stDev = 8.0;" +
                    "float stDevSQ = 2.0 * stDev * stDev;" +
                    "float aa = 0.398 / stDev;" +
                    "const float rad = 7.0;" +
                    "vec4 sum = vec4(0.0);" +
                    "float normDistSum = 0.0;" +
                    "float gt;" +
                    "for (float i = -rad; i <= rad;i++) {" +
                    "gt = gauss(i,aa,stDevSQ);" +
                    "normDistSum += gt;" +
                    "sum += texture2D(u_tex, vec2(gl_FragCoord.x+i,gl_FragCoord.y)/u_res) * gt;" +
                    "}" +
                    "gl_FragColor = sum / vec4(normDistSum);" +
                    "}";

    public GaussianBlur(View mTargetView) {
        this.mTargetView = mTargetView;
    }

    public void setScaleFactor(float scaleFactor) {
        this.scaleFactor = scaleFactor;
        mSWidth = mWidth * scaleFactor;
        mSHeight = mHeight * scaleFactor;
    }

    public void create(FloatBuffer vertexBuffer, ShortBuffer indicesBuffer, String mVertexShaderCode) {
        mVertexBuffer = vertexBuffer;
        mIndicesBuffer = indicesBuffer;

        mVBlurProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(
                mVBlurProgram,
                GLUtil.loadShader(GLES20.GL_VERTEX_SHADER, mVertexShaderCode)
        );
        GLES20.glAttachShader(
                mVBlurProgram,
                GLUtil.loadShader(GLES20.GL_FRAGMENT_SHADER, mVBlurShaderCode)
        );
        GLES20.glLinkProgram(mVBlurProgram);

        mHBlurProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(
                mHBlurProgram,
                GLUtil.loadShader(GLES20.GL_VERTEX_SHADER, mVertexShaderCode)
        );
        GLES20.glAttachShader(
                mHBlurProgram,
                GLUtil.loadShader(GLES20.GL_FRAGMENT_SHADER, mHBlurShaderCode)
        );
        GLES20.glLinkProgram(mHBlurProgram);
    }

    public void layout(int width, int height) {
        deleteFBO();
        mWidth = width;
        mHeight = height;

        mSWidth = mWidth * scaleFactor;
        mSHeight = mHeight * scaleFactor;

        mInputBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        texture = new int[] {1};

        mBlurHFrameBuffer = new int[] {1};
        mBlurHDepthBuffer = new int[] {1};

        GLES20.glGenFramebuffers(1, mBlurHFrameBuffer, 0);
        GLES20.glGenRenderbuffers(1, mBlurHDepthBuffer, 0);
        GLES20.glGenTextures(1, texture, 0);

        configTexture(texture[0]);
        configBuffers((int) mSWidth, (int) mSHeight,mBlurHDepthBuffer[0]);
    }

    public void clean() {
        if (mVBlurProgram != 0) {
            GLES20.glDeleteProgram(mVBlurProgram);
        }
        if (mHBlurProgram != 0) {
            GLES20.glDeleteProgram(mHBlurProgram);
        }
        deleteFBO();
    }

    public void draw() {
        drawBitmap();
        horizontal();
        vertical();
    }

    private void horizontal() {
        GLES20.glViewport(0, 0, (int) mSWidth, (int) mSHeight);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, mBlurHFrameBuffer[0]);
        GLES20.glFramebufferTexture2D(
                GLES20.GL_FRAMEBUFFER,
                GLES20.GL_COLOR_ATTACHMENT0,
                GLES20.GL_TEXTURE_2D,
                texture[0],
                0
        );
        GLES20.glFramebufferRenderbuffer(
                GLES20.GL_FRAMEBUFFER,
                GLES20.GL_DEPTH_ATTACHMENT,
                GLES20.GL_RENDERBUFFER,
                mBlurHDepthBuffer[0]
        );

        if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER)
                != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            Log.d(TAG, "onDrawFrame: FRAME_BUFFER_NOT_COMPLETE");
            return;
        }

        GLES20.glUseProgram(mHBlurProgram);
        GLES20.glClearColor(0f, 1f, 0f, 1f);
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT | GLES20.GL_COLOR_BUFFER_BIT);

        int positionHandle = GLES20.glGetAttribLocation(mHBlurProgram, "position");
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(
                positionHandle,
                2,
                GLES20.GL_FLOAT,
                false,
                8,
                mVertexBuffer
        );

        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, mInputBitmap, 0);
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0]);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(mHBlurProgram, "u_tex"), 0);

        GLES20.glUniform2f(
                GLES20.glGetUniformLocation(mHBlurProgram, "u_res"),
                mSWidth,
                mSHeight
        );

        GLES20.glUniform2f(
                GLES20.glGetUniformLocation(mHBlurProgram, "tex_res"),
                mSWidth,
                mSHeight
        );

        GLES20.glDrawElements(
                GLES20.GL_TRIANGLES,
                mIndicesBuffer.capacity(), // rect
                GLES20.GL_UNSIGNED_SHORT,
                mIndicesBuffer
        );
        GLES20.glDisableVertexAttribArray(positionHandle);
    }

    private void vertical() {
        GLES20.glBindFramebuffer(
                GLES20.GL_FRAMEBUFFER,
                0
        );
        GLES20.glUseProgram(mVBlurProgram);
        GLES20.glViewport(0,0, (int) mWidth, (int) mHeight);
        GLES20.glClearColor(1f, 1f, 1f, 1f);
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT | GLES20.GL_COLOR_BUFFER_BIT);

        int positionHandle = GLES20.glGetAttribLocation(mVBlurProgram, "position");
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(
                positionHandle,
                2,
                GLES20.GL_FLOAT,
                false,
                8,
                mVertexBuffer
        );

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0]);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(mVBlurProgram, "u_tex"), 0);

        GLES20.glUniform1f(GLES20.glGetUniformLocation(mVBlurProgram, "resFactor"), scaleFactor);

        GLES20.glUniform2f(
                GLES20.glGetUniformLocation(mVBlurProgram, "u_res"),
                mWidth,
                mHeight
        );

        GLES20.glDrawElements(
                GLES20.GL_TRIANGLES,
                mIndicesBuffer.capacity(), // rect
                GLES20.GL_UNSIGNED_SHORT,
                mIndicesBuffer
        );
        GLES20.glDisableVertexAttribArray(positionHandle);
    }

    private void configTexture(int texture) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_S,
                GLES20.GL_CLAMP_TO_EDGE
        );
        GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_T,
                GLES20.GL_CLAMP_TO_EDGE
        );
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
    }

    private void configBuffers(
            int w,
            int h,
            int depthBuffer
    ) {
        int[] buf = new int[w * h];
        IntBuffer mTexBuffer = ByteBuffer.allocateDirect(buf.length * Float.BYTES)
                .order(ByteOrder.nativeOrder()).asIntBuffer();

        GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D,
                0, GLES20.GL_RGB, w, h, 0,
                GLES20.GL_RGB, GLES20.GL_UNSIGNED_SHORT_5_6_5, mTexBuffer
        );

        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, depthBuffer);
        GLES20.glRenderbufferStorage(
                GLES20.GL_RENDERBUFFER,
                GLES20.GL_DEPTH_COMPONENT16,
                w,
                h
        );
    }

    private void deleteFBO() {
        if (mInputBitmap != null && !mInputBitmap.isRecycled()) {
            mInputBitmap.recycle();
        }

        if (mBlurHFrameBuffer != null) {
            GLES20.glDeleteFramebuffers(1, mBlurHFrameBuffer, 0);
        }

        if (texture != null) {
            GLES20.glDeleteTextures(1, texture, 0);
        }

        if (mBlurHDepthBuffer != null) {
            GLES20.glDeleteRenderbuffers(1, mBlurHDepthBuffer, 0);
        }
    }

    private void drawBitmap() {
        mCanvas.setBitmap(mInputBitmap);
        mCanvas.translate(0f, -mTargetView.getScaleY());
        mTargetView.draw(mCanvas);
    }
}
