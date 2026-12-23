package com.qiplat.open.ui.util;

import android.content.Context;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * @author haydar
 * @description 常用的各种振动效果, 仅针对26以上，低版本不振动
 * @date 8/7/21 3:19 AM
 */
public class VibratorUtils {
    /**
     * 单击常用
     */
    public static void click(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
                return;
            }
            vibrator.vibrate(VibrationEffect.createOneShot(15, 50));
        }
    }

    /**
     * 轻击
     */
    public static void tap(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(3, 100));
        }
    }

    /**
     * 长按常用
     */
    public static void longClick(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK));
                return;
            }
            vibrator.vibrate(VibrationEffect.createWaveform(
                    new long[]{5, 5},
                    new int[]{255, 0},
                    -1));
        }
    }

    /**
     * 错误提示之类的
     */
    public static void tips(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK));
                return;
            }
            vibrator.vibrate(VibrationEffect.createWaveform(
                    new long[]{20, 50, 20},
                    new int[]{255, 0, 255},
                    -1));
        }
    }

    /**
     * 勾选时常用
     */
    public static void tick(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK));
                return;
            }
            vibrator.vibrate(VibrationEffect.createOneShot(5, 50));
        }
    }


}