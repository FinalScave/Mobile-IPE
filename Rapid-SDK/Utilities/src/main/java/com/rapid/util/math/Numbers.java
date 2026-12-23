package com.rapid.util.math;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

public final class Numbers {
    public static double getDouble(String value, int scale) {
        return new BigDecimal(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    public static double getDouble(double value, int scale) {
        return new BigDecimal(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    public static float getFloat(String value, int scale) {
        return new BigDecimal(value).setScale(4, RoundingMode.HALF_UP).floatValue();
    }

    public static float getFloat(double value, int scale) {
        return new BigDecimal(value).setScale(4, RoundingMode.HALF_UP).floatValue();
    }

    public static int randInt(int min, int max) {
        Random rand = new Random();
        return rand.nextInt((max - min) + 1) + min;
    }
}
