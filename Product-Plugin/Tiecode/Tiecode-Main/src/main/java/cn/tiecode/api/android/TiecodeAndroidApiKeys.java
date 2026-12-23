package cn.tiecode.api.android;

import com.rapid.framework.data.Key;

import cn.tiecode.api.TiecodeApiKeys;
import cn.tiecode.api.android.provider.ExceptionTranslatorService;

public interface TiecodeAndroidApiKeys extends TiecodeApiKeys {
    Key<ExceptionTranslatorService> PROVIDER_EXCEPTION_TRANSLATOR = new Key<>(ExceptionTranslatorService.class);
}
