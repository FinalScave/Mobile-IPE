package com.qiplat.develop.framework.common.crash;

import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;

/**
 * @author XiaYu
 */
public final class Cockroach {
    
    public interface ExceptionHandler {
        void handleException(Thread thread, Throwable throwable);
    }
    
    private static volatile Cockroach sInstance;
    private final Object mLock = new Object();
    
    private ExceptionHandler mExceptionHandler;
    private Thread.UncaughtExceptionHandler mOriginalUncaughtHandler;
    private volatile boolean mIsInstalled = false;
    private volatile boolean mIsMainLoopOverridden = false;
    private WeakReference<Handler> mMainHandlerRef;
    
    private Cockroach() {}
    
    public static Cockroach getInstance() {
        if (sInstance == null) {
            synchronized (Cockroach.class) {
                if (sInstance == null) {
                    sInstance = new Cockroach();
                }
            }
        }
        return sInstance;
    }
    
    public void install(ExceptionHandler exceptionHandler) {
        synchronized (mLock) {
            if (mIsInstalled) {
                return;
            }
            if (exceptionHandler == null) {
                throw new IllegalArgumentException("ExceptionHandler cannot be null");
            }
            
            mExceptionHandler = exceptionHandler;
            overrideMainLooper();
            overrideUncaughtExceptionHandler();
            mIsInstalled = true;
        }
    }
    
    public void uninstall() {
        synchronized (mLock) {
            if (!mIsInstalled) {
                return;
            }
            
            if (mOriginalUncaughtHandler != null) {
                Thread.setDefaultUncaughtExceptionHandler(mOriginalUncaughtHandler);
                mOriginalUncaughtHandler = null;
            }
            
            if (mIsMainLoopOverridden) {
                quitMainLoop();
                mIsMainLoopOverridden = false;
            }
            
            mExceptionHandler = null;
            mIsInstalled = false;
        }
    }
    
    private void quitMainLoop() {
        Handler mainHandler = mMainHandlerRef != null ? mMainHandlerRef.get() : null;
        if (mainHandler != null && Looper.getMainLooper() != null) {
            if (Thread.currentThread() == Looper.getMainLooper().getThread()) {
                throw new QuitCockroachException("取消俘获");
            } else {
                mainHandler.post(() -> {
                    throw new QuitCockroachException("取消俘获");
                });
            }
        }
    }
    
    private void overrideMainLooper() {
        if (mIsMainLoopOverridden) {
            return;
        }
        
        Handler mainHandler = new Handler(Looper.getMainLooper());
        mMainHandlerRef = new WeakReference<>(mainHandler);
        
        mainHandler.post(() -> {
            while (true) {
                try {
                    Looper.loop();
                    break;
                } catch (QuitCockroachException e) {
                    break;
                } catch (Throwable e) {
                    handleMainThreadException(e);
                }
            }
        });
        mIsMainLoopOverridden = true;
    }
    
    private void handleMainThreadException(Throwable throwable) {
        if (mExceptionHandler != null) {
            try {
                mExceptionHandler.handleException(Looper.getMainLooper().getThread(), throwable);
            } catch (Throwable handlerException) {
                if (mOriginalUncaughtHandler != null) {
                    mOriginalUncaughtHandler.uncaughtException(
                        Looper.getMainLooper().getThread(), 
                        handlerException
                    );
                }
            }
        }
    }
    
    private void overrideUncaughtExceptionHandler() {
        mOriginalUncaughtHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            if (mExceptionHandler != null) {
                try {
                    mExceptionHandler.handleException(t, e);
                } catch (Throwable handlerException) {
                    if (mOriginalUncaughtHandler != null) {
                        mOriginalUncaughtHandler.uncaughtException(t, e);
                    }
                }
            } else if (mOriginalUncaughtHandler != null) {
                mOriginalUncaughtHandler.uncaughtException(t, e);
            }
        });
    }
    
    public boolean isInstalled() {
        return mIsInstalled;
    }
    
    private static class QuitCockroachException extends RuntimeException {
        QuitCockroachException(String message) {
            super(message);
        }
    }
    
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("cannot clone");
    }
}