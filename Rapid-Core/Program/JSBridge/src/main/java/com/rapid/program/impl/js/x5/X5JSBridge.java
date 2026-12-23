package com.rapid.program.impl.js.x5;

import android.content.Context;

import com.rapid.boot.annotation.JSRegistry;
import com.rapid.util.reflect.Reflect;
import com.tencent.smtt.sdk.WebView;

@JSRegistry(
        className = X5JSBridge.delegateClassName,
        methodName = X5JSBridge.delegateMethodName
)
public class X5JSBridge {
    public final static String TAG = X5JSBridge.class.getSimpleName();
    public final static String delegateClassName = "com.rapid.program.impl.js.x5.X5JSBridgeImpl";
    public final static String delegateMethodName = "register";

    public static void register(Context context, WebView webView) {
        Reflect.on(delegateClassName).call(delegateMethodName, context, webView);
    }
}
