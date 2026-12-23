package com.rapid.util.android;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewAnimationUtils;

public class PopupMenuAnimation {

    /**
     * 返回格式
     */
    public static final class Size {
        private final int width;
        private final int height;

        Size(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }
    }

    public static Size getSize(final Activity activity) {
        DisplayMetrics metrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay()
                .getMetrics(metrics);
        final int mWidth = metrics.widthPixels;
        final int mHeight = metrics.heightPixels;
        return new Size(mWidth, mHeight);
    }

    /**
     * 旋转
     */
    public static void myRotation(long duration, float angle, View... views) {
        for (View viewItem : views) {
            viewItem.animate().rotation(angle).setDuration(duration);
        }
    }

    /**
     * 菜单陆续弹出
     */
    public static void myMenuShakeUp(View... views) {
        int i = 0;
        for (final View viewItem : views) {
            viewItem.postDelayed(() -> {
                viewItem.setVisibility(View.VISIBLE);
                ValueAnimator fadeAnim = ObjectAnimator.ofFloat(viewItem, "translationY", 600, 0);
                fadeAnim.setDuration(300);
                KickBackAnimation kickAnimator = new KickBackAnimation();
                kickAnimator.setDuration(150);
                fadeAnim.setEvaluator(kickAnimator);
                fadeAnim.start();
            }, i * 50 + 100);
            i++;
        }
    }

    /**
     * 菜单陆续推出
     */
    public static void myMenuPushUp(View... views) {
        int i = 0;
        for (final View viewItem : views) {
            viewItem.postDelayed(() -> {
                viewItem.setVisibility(View.VISIBLE);
                ValueAnimator fadeAnim;
                fadeAnim = ObjectAnimator.ofFloat(viewItem, "translationY", 300, 150, 75, 0, -20, 0);
                fadeAnim.setDuration(200);
                fadeAnim.start();
            }, i * 70);
            i++;
        }
    }

    /**
     * 菜单陆续隐出
     */
    public static void myMenuFadeUp(View... views) {
        int i = 0;
        for (final View viewItem : views) {
            viewItem.postDelayed(() -> {
                viewItem.setVisibility(View.VISIBLE);
                ValueAnimator fadeAnim = ObjectAnimator.ofFloat(viewItem, "alpha", 0.3f, 1);
                fadeAnim.setDuration(150);
                fadeAnim.start();
            }, i * 70);
            i++;
        }
    }

    /**
     * 菜单陆续绽放
     */
    public static void myMenuBloomUp(View... views) {
        int i = 0;
        for (final View viewItem : views) {
            viewItem.postDelayed(() -> {
                viewItem.setVisibility(View.VISIBLE);
                ValueAnimator fadeAnim = ObjectAnimator.ofFloat(viewItem, "scaleY", 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 1);
                fadeAnim.setDuration(150);
                ValueAnimator fadeAnim2 = ObjectAnimator.ofFloat(viewItem, "scaleX", 0.8f, 0.9f, 1);
                fadeAnim.setDuration(150);
                fadeAnim.start();
                fadeAnim2.start();
            }, i * 30);
            i++;
        }
    }


    /**
     * 圆形拓展展开
     */
    public static void showCircleAnimation(final long duration,
                                           final int x,
                                           final int y,
                                           final AnimatorListenerAdapter animatorListenerAdapter,
                                           final View... views
    ) {
        for (final View viewItem : views) {
            viewItem.post(() -> {
                try {
                    //圆形扩展的动画
//                    int x = mWidth / 2;
                    Animator animator = ViewAnimationUtils.createCircularReveal(viewItem, x,
                            y, 0, viewItem.getHeight());
                    animator.addListener(animatorListenerAdapter);
                    animator.setDuration(duration);
                    animator.start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    /**
     * 圆形收缩
     */
    public static void closeCircleAnimation(final long duration,
                                            final int x,
                                            final int y,
                                            final AnimatorListenerAdapter animatorListenerAdapter,
                                            final View... views
    ) {
        for (final View viewItem : views) {
            viewItem.post(() -> {
                try {
                    Animator animator = ViewAnimationUtils.createCircularReveal(viewItem, x,
                            y, viewItem.getHeight(), 0);
                    animator.addListener(animatorListenerAdapter);
                    animator.setDuration(duration);
                    animator.start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }


}
