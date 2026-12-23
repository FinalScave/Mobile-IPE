package cn.tiecode.android.extension.point;

import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

import cn.tiecode.android.extension.activation.ExceptionTranslatorActivator;

public class ExceptionTranslatorPoint implements ExtensionPoint {
    public final static String NAME = "tiecode.android.exceptionTranslator";
    private ExceptionTranslatorActivator activator = new ExceptionTranslatorActivator();

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
