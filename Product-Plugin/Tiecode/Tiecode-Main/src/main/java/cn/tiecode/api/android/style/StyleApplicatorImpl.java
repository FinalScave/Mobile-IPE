package cn.tiecode.api.android.style;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import cn.tiecode.api.android.style.graphics.Corners;
import cn.tiecode.api.android.style.graphics.DimenUtils;
import cn.tiecode.api.android.style.graphics.Item;
import cn.tiecode.api.android.style.graphics.Selector;
import cn.tiecode.api.android.style.graphics.Shape;
import cn.tiecode.api.android.style.graphics.Solid;
import cn.tiecode.api.android.style.graphics.Stroke;
import cn.tiecode.api.android.style.graphics.StyleNode;

/**
 * StyleApplicator 实现类
 */
public class StyleApplicatorImpl implements StyleApplicator {
    @Override
    public void applyView(View view, StyleNode node) {
        if (node instanceof Selector) {
            applySelector(view, (Selector) node);
        } else if (node instanceof Shape) {
            applyShape(view, (Shape) node);
        }
    }

    private void applySelector(View view, Selector selector) {
        if (selector.items == null) {
            return;
        }
        StateListDrawable listDrawable = new StateListDrawable();
        for (Item item : selector.items) {
            int[] state = getState(item);
            Drawable drawable = shapeDrawable(view.getContext(), item.shape);
            listDrawable.addState(state, drawable);
        }
        view.setBackground(listDrawable);
    }

    private int[] getState(Item item) {
        List<Integer> states = new ArrayList<>();
        List<Item.State> modelStates = item.states;
        for (int i = 0, size = modelStates.size(); i < size; i++) {
            Item.State state = modelStates.get(i);
            if (!state.value) {
                continue;
            }
            String stateName = state.name;
            switch (stateName) {
                case "android:state_pressed":
                    states.add(android.R.attr.state_pressed);
                    break;
                case "android:state_active":
                    states.add(android.R.attr.state_active);
                    break;
                case "android:state_checked":
                    states.add(android.R.attr.state_checked);
                    break;
                case "android:state_selected":
                    states.add(android.R.attr.state_selected);
                    break;
            }
        }
        int[] result = new int[states.size()];
        for (int i = 0; i < states.size(); i++) {
            result[i] = states.get(i);
        }
        return result;
    }

    private void applyShape(View view, Shape shape) {
        Drawable drawable = shapeDrawable(view.getContext(), shape);
        view.setBackground(drawable);
    }

    private Drawable shapeDrawable(Context context, Shape shape) {
        GradientDrawable drawable = new GradientDrawable();
        if (shape.shape != null) {
            switch (shape.shape) {
                case "rectangle":
                    drawable.setShape(GradientDrawable.RECTANGLE);
                    break;
                case "line":
                    drawable.setShape(GradientDrawable.LINE);
                    break;
                case "oval":
                    drawable.setShape(GradientDrawable.OVAL);
                    break;
                case "ring":
                    drawable.setShape(GradientDrawable.RING);
                    break;
            }
        }
        Corners corners = shape.corners;
        if (corners != null) {
            if (corners.radius == null) {
                float[] radii = new float[4];
                radii[0] = DimenUtils.getDimen(context, corners.topLeftRadius);
                radii[1] = DimenUtils.getDimen(context, corners.topRightRadius);
                radii[2] = DimenUtils.getDimen(context, corners.bottomLeftRadius);
                radii[3] = DimenUtils.getDimen(context, corners.bottomRightRadius);
                drawable.setCornerRadii(radii);
            } else {
                drawable.setCornerRadius(DimenUtils.getDimen(context, corners.radius));
            }
        }
        Stroke stroke = shape.stroke;
        if (stroke != null) {
            if (stroke.dashWidth != null && stroke.color != null) {
                drawable.setStroke(
                        DimenUtils.getDimen(context, stroke.width),
                        getColor(stroke.color),
                        DimenUtils.getDimen(context, stroke.dashWidth), 0);
            } else if (stroke.color != null) {
                drawable.setStroke(DimenUtils.getDimen(context, stroke.width), getColor(stroke.color));
            }
        }
        Solid solid = shape.solid;
        if (solid != null) {
            drawable.setColor(getColor(solid.color));
        }
        return drawable;
    }

    private int getColor(String text) {
        if (text != null && text.startsWith("#")) {
            return Color.parseColor(text);
        }
        return 0XFF000000;
    }
}
