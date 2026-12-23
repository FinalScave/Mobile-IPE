package com.rapid.util.android.layout;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;

/**
 * 快速布局工具类
 */
public abstract class AbstractLayout<P extends ViewGroup.LayoutParams> {
    protected View view;
    protected P params;

    protected AbstractLayout(View view) {
        this.view = view;
        this.params = (P) view.getLayoutParams();
        if (params == null) {
            throw new RuntimeException("view must be added in ViewGroup");
        }
    }

    public AbstractLayout<P> width(int widthDp) {
        params.width = Layout.dp2px(view.getContext(), widthDp);
        return this;
    }

    public AbstractLayout<P> widthPx(int widthPx) {
        params.width = widthPx;
        return this;
    }

    public AbstractLayout<P> height(int heightDp) {
        params.height = Layout.dp2px(view.getContext(), heightDp);
        return this;
    }

    public AbstractLayout<P> heightPx(int heightPx) {
        params.height = heightPx;
        return this;
    }

    public AbstractLayout<P> weight(float weight) {
        ((LinearLayout.LayoutParams) params).weight = weight;
        return this;
    }

    public AbstractLayout<P> margins(int margin) {
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.params;
        int dpMargin = Layout.dp2px(view.getContext(), margin);
        marginLayoutParams.leftMargin = dpMargin;
        marginLayoutParams.topMargin = dpMargin;
        marginLayoutParams.rightMargin = dpMargin;
        marginLayoutParams.bottomMargin = dpMargin;
        return this;
    }

    public AbstractLayout<P> marginLeft(int margin) {
        ((ViewGroup.MarginLayoutParams) params).leftMargin = Layout.dp2px(view.getContext(), margin);
        return this;
    }

    public AbstractLayout<P> marginTop(int margin) {
        ((ViewGroup.MarginLayoutParams) params).topMargin = Layout.dp2px(view.getContext(), margin);
        return this;
    }

    public AbstractLayout<P> marginRight(int margin) {
        ((ViewGroup.MarginLayoutParams) params).rightMargin = Layout.dp2px(view.getContext(), margin);
        return this;
    }

    public AbstractLayout<P> marginBottom(int margin) {
        ((ViewGroup.MarginLayoutParams) params).bottomMargin = Layout.dp2px(view.getContext(), margin);
        return this;
    }

    public AbstractLayout<P> gravity(int gravity) {
        if (view instanceof TextView) {
            ((TextView) view).setGravity(gravity);
        }
        return this;
    }

    public AbstractLayout<P> layoutGravity(int gravity) {
        if (params instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) params).gravity = gravity;
        } else if (params instanceof FrameLayout.LayoutParams) {
            ((FrameLayout.LayoutParams) params).gravity = gravity;
        } else {
            try {
                Field field = params.getClass().getField("gravity");
                field.setAccessible(true);
                field.set(params, gravity);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return this;
    }

    public LayoutInLinear inLinear() {
        return new LayoutInLinear(view);
    }

    public void apply() {
        this.view.setLayoutParams(params);
        this.view = null;
        this.params = null;
    }
}
