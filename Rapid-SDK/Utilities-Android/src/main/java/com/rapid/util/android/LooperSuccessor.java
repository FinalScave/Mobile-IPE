package com.rapid.util.android;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.annotation.NonNull;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Looper 接管工具,接替 Looper 的循环逻辑
 * @author Scave
 */
public final class LooperSuccessor {
    private static IntrusionHandler handler;

    /**
     * 接管Looper的循环逻辑
     */
    public static void takeOver() {
        handler = new IntrusionHandler(Looper.getMainLooper());
        try {
            Looper.getMainLooper();
            Looper.loop();
        } catch (WaitingDoneException ignore) { }
    }

    /**
     * 让出 Looper 循环权力<br>
     * 由于 Looper 循环逻辑已被接管，只需要向我们的 Handler 发信息，使 Handler 主动抛出一个异常，
     * 接管的 loop 循环会抛出异常，此后就会回到原来正常的 Looper 循环
     */
    public static void giveUp() {
        handler.sendMessage(handler.obtainMessage());
    }

    private static class IntrusionHandler extends Handler {
        private final AtomicBoolean isCanceled = new AtomicBoolean(false);

        public IntrusionHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(@NonNull Message msg) {
            if (isCanceled.compareAndSet(false, true)) {
                throw new WaitingDoneException();
            }
        }
    }

    private static class WaitingDoneException extends RuntimeException {
    }
}
