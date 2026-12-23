package com.qiplat.open.ui.widget.blur;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

/**
 * 动态高斯模糊视图，该视图可指定目标模糊视图，当目标视图刷新时，本视图也会进行模糊刷新
 */
public class DynamicBlurView extends GLSurfaceView {
    private View targetView;
    private Handler uiHandler = new Handler(Looper.getMainLooper());
    private BlurRenderer renderer;

    public DynamicBlurView(Context context) {
        super(context);
    }

    public DynamicBlurView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setTargetView(View targetView) {
        this.targetView = targetView;
        // 使用GLES 2.x
        setEGLContextClientVersion(2);

        this.renderer = new BlurRenderer(targetView);
        setRenderer(renderer);
        // 使用手动刷新模式，在主动 requestRender 时才刷新渲染
        setRenderMode(RENDERMODE_WHEN_DIRTY);

        targetView.post(() -> {
            targetView.getViewTreeObserver().addOnDrawListener(this::requestRender);
        });
    }

    public void release() {
        if (renderer != null) {
            renderer.release();
        }
    }

    public void setDebugListener(BlurRenderer.DebugListener listener) {
        renderer.debugListener = listener;
    }
}
