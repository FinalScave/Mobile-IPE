package com.qiplat.develop.framework;

import android.util.Log;
import android.widget.Toast;

import androidx.annotation.IntDef;

import com.rapid.api.Platform;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 原子能力控制器。
 * 目前，我们在App上层实现了针对书契不同子平台的原子能力开启和关闭功能，
 * 通过AppConfig.Feature中变量控制某些原子能力的开启和关闭，但存在一个问题，在某些时候
 * 针对不同原子能力的越界使用，我们需要不同的处理策略，也许是抛出异常，也许是给出提示，也许是打印日志...
 * 所以在这个类中，封装一些处理策略，用于处理第三方插件越界调用原子能力的行为
 */
public final class AtomicAbilityController {
    private static final String TAG = "AtomicAbilityController";
    public final static int USURPATION_LOW = 0;
    public final static int USURPATION_MEDIUM = 1;
    public final static int USURPATION_HIGH = 2;
    private final static UsurpationDetailStrategy THROW_EXCEPTION = new UsurpationDetailStrategy() {
        @Override
        public boolean acceptMessageFromApp(@UsurpationLevel int level, String message) {
            throw new UnsupportedOperationException(message);
        }
    };
    private final static UsurpationDetailStrategy TOAST = new UsurpationDetailStrategy() {
        @Override
        public boolean acceptMessageFromApp(@UsurpationLevel int level, String message) {
            Toast.makeText(
                    Platform.getApplicationContext(),
                    message,
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        }
    };
    private final static UsurpationDetailStrategy LOG_TO_SYSTEM = new UsurpationDetailStrategy() {
        @Override
        public boolean acceptMessageFromApp(@UsurpationLevel int level, String message) {
            Log.e("QIPLAT_ERROR", message);
            return true;
        }
    };
    private final static UsurpationDetailStrategy LOG_TO_FILE = new UsurpationDetailStrategy() {
        @Override
        public boolean acceptMessageFromApp(@UsurpationLevel int level, String message) {
            Log.e(TAG, message);
            return true;
        }
    };
    private static UsurpationDetailStrategy detailStrategy = TOAST;

    public static boolean isProhibited(boolean condition, @UsurpationLevel int level, String message) {
        if (condition) {
            return false;
        }
        return detailStrategy.acceptMessageFromApp(level, message);
    }

    public static void error(String message) {
        THROW_EXCEPTION.acceptMessageFromApp(USURPATION_HIGH, message);
    }

    public static void log(String message) {
        LOG_TO_FILE.acceptMessageFromApp(USURPATION_LOW, message);
    }

    public static void toast(String message) {
        TOAST.acceptMessageFromApp(USURPATION_MEDIUM, message);
    }

    public static void setUsurpationDetailStrategy(UsurpationDetailStrategy strategy) {
        detailStrategy = strategy;
    }

    public interface UsurpationDetailStrategy {
        /**
         * 接收App传过来的越界调用行为信息
         * @param message 越界行为信息
         * @return 是否禁止向下执行，如果禁止则返回true，如果允许后续操作，则返回false
         */
        boolean acceptMessageFromApp(@UsurpationLevel int level, String message);
    }

    @IntDef({USURPATION_LOW, USURPATION_MEDIUM, USURPATION_HIGH})
    @Retention(RetentionPolicy.CLASS)
    @Target({ElementType.FIELD, ElementType.PARAMETER})
    public @interface UsurpationLevel {}
}
