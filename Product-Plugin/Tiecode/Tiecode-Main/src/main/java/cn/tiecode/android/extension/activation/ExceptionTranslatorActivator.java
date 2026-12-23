package cn.tiecode.android.extension.activation;

import com.rapid.api.Platform;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.program.jvm.PluginWrapper;

import org.json.JSONObject;

import cn.tiecode.api.android.TiecodeAndroidApiKeys;
import cn.tiecode.api.android.provider.ExceptionTranslator;
import cn.tiecode.api.android.provider.ExceptionTranslatorService;

public class ExceptionTranslatorActivator extends BaseJSONActivator {
    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String target = data.getString("target");
        assertConfigNotNull(target, "target");
        String className = data.getString("class");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        ExceptionTranslator theme = (ExceptionTranslator) Assembly.newObject(loader, className);
        assertInstanceNotNull(theme, className);
        ExceptionTranslatorService provider = Platform.getService(TiecodeAndroidApiKeys.PROVIDER_EXCEPTION_TRANSLATOR);
        provider.registerTranslator(target, theme);
    }
}
