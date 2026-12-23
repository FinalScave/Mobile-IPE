package com.qiplat.open.ui.widget.firework;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

import java.util.LinkedList;

/**
 * Modified by Tiecode Project Team
 * Origin: https://github.com/covetcode/EditTextFirework-Demo/edit/master/edittextfirework/src/main/java/com/wayww/edittextfirework/FireworkView.java
 */
public class QiFireworkView extends View {
    private final LinkedList<Firework> fireworks = new LinkedList<>();
    private int windSpeed;

    public QiFireworkView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public QiFireworkView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public QiFireworkView(Context context) {
        super(context);
    }

    public void play(float x, float y, int direction){
        final Firework firework = new Firework(new Firework.Location(x, y), direction);
        firework.addAnimationEndListener(new Firework.AnimationEndListener() {
            @Override
            public void onAnimationEnd() {
                //动画结束后把firework移除，当没有firework时不会刷新页面
                fireworks.remove(firework);
            }
        });
        fireworks.add(firework);
        firework.fire();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (int i =0 ; i<fireworks.size(); i++){
            fireworks.get(i).draw(canvas);
        }
        if (fireworks.size()>0)
            invalidate();
    }

}
