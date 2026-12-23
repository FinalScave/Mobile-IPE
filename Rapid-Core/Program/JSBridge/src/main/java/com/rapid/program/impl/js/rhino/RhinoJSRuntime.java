package com.rapid.program.impl.js.rhino;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.ArgumentsAdapter;
import com.rapid.framework.program.js.JSRuntime;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;

import org.mozilla.javascript.ArrowFunction;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.NativeObject;
import org.mozilla.javascript.ScriptableObject;

import java.io.File;

public final class RhinoJSRuntime implements JSRuntime {
    static {
        Platform.getService(CommonServiceKeys.COMMAND).addArgumentsAdapter(NativeObject.class, Arguments::new);
    }
    public final static String BRIDGE_FILE = "RapidJSBridge.js";
    private static ThreadLocal<Context> sContextInstances = new ThreadLocal<>();
    private ScriptableObject scope;

    public RhinoJSRuntime() {
        reset();
    }

    public static Context sharedContext() {
        Context currentThreadContext = sContextInstances.get();
        if (currentThreadContext == null) {
            //currentThreadContext = new RhinoAndroidHelper(Platform.getApplicationContext()).enterContext();
            currentThreadContext = Context.enter();
            currentThreadContext.setOptimizationLevel(-1);
            sContextInstances.set(currentThreadContext);
        }
        return currentThreadContext;
    }

    @Override
    public void loadBuiltinEnv() {
        try {
            setJavaObject("runtime", this);
            String builtinCode = AssetUtils.readAsset(Platform.getApplicationContext(), "builtin.js");
            sharedContext().evaluateString(scope, builtinCode, null, 0, null);
            /*android.content.Context applicationContext = Platform.getApplicationContext();
            String bridgeCode = AssetUtils.readAsset(applicationContext, BRIDGE_FILE);
            sharedContext().evaluateString(scope, bridgeCode, null, 0, null);*/
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setJavaObject(String name, Object javaObject) {
        putJavaObject(scope, name, javaObject);
    }

    @Override
    public Object runScriptFile(File file) throws Exception {
        loadBuiltinEnv();
        setJavaObject("localPath", file.getParent());
        String fileCode = FileUtils.readFile(file);
        return sharedContext().evaluateString(scope, fileCode, file.getPath(), 0, null);
    }

    @Override
    public Object runScript(String code) throws Exception {
        return sharedContext().evaluateString(scope, code, null, 0, null);
    }

    @Override
    public Object callFunction(String functionName, Object... params) throws Exception {
        Object function = scope.get(functionName, scope);
        if (function instanceof Function) {
            return ((Function) function).call(sharedContext(), scope, scope, params);
        } else {
            return null;
        }
    }

    @Override
    public Object getVariable(String variableName) {
        return scope.get(variableName);
    }

    @Override
    public void reset() {
        Context sharedContext = sharedContext();
        this.scope = new ImporterTopLevel(sharedContext);
    }

    /**
     * 执行JS代码
     *
     * @param code         JS代码
     * @param functionName 函数名称
     * @param params       参数
     */
    public ScriptableObject callFunction(String code, String functionName, Object... params) {
        try {
            sharedContext().evaluateString(scope, code, null, 0, null);
            Function function = (Function) scope.get(functionName, scope);
            ScriptableObject result = (ScriptableObject) function.call(sharedContext(), scope, scope, params);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取JS对象中的变量
     *
     * @param object  JS对象
     * @param varName 变量名称
     */
    public ScriptableObject getJSObjectVariable(ScriptableObject object, String varName) {
        if (object == null) {
            return null;
        }
        try {
            ScriptableObject result = (ScriptableObject) object.get(varName);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 执行JS对象中的函数(也许是箭头函数)
     *
     * @param object       JS对象
     * @param functionName 函数在JS对象中的名称
     * @param params       调用参数
     */
    public ScriptableObject callJSObjectFunction(ScriptableObject object, String functionName, Object... params) {
        if (object == null) {
            return null;
        }
        Object[] safeParams = {};
        if (params != null) {
            safeParams = params;
        }
        try {
            Object member = object.get(functionName);
            if (member instanceof ArrowFunction) {
                Object result = ((ArrowFunction) member).call(sharedContext(), scope, scope, safeParams);
                return (ScriptableObject) result;
            } else if (member instanceof Function) {
                Object result = ((Function) member).call(sharedContext(), scope, scope, safeParams);
                return (ScriptableObject) result;
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 从JS对象中获取类型为String的变量值
     *
     * @param object        JS对象
     * @param stringVarName 变量名
     */
    public String getStringInJSObject(ScriptableObject object, String stringVarName) {
        if (object == null) {
            return null;
        }
        try {
            Object member = object.get(stringVarName);
            return member == null ? null : Context.toString(member);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void putJavaObject(ScriptableObject scope, String name, Object javaObject) {
        Object jsObject = Context.javaToJS(javaObject, scope);
        ScriptableObject.putProperty(scope, name, jsObject);
    }
}
