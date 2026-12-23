package cn.tiecode.api.android.provider;

import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

import cn.tiecode.api.android.TiecodeAndroidApiKeys;

public class ExceptionTranslatorProviderAssembler extends GlobalServiceAssembler<ExceptionTranslatorService> {
    @Override
    public Key<ExceptionTranslatorService> getKey() {
        return TiecodeAndroidApiKeys.PROVIDER_EXCEPTION_TRANSLATOR;
    }
}