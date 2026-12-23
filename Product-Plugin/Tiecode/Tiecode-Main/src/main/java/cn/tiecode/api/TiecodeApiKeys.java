package cn.tiecode.api;

import com.rapid.framework.data.Key;

import cn.tiecode.api.provider.CryptoService;
import cn.tiecode.api.tool.TiecodeSdk;

public interface TiecodeApiKeys {
    //提供器
    Key<CryptoService> PROVIDER_CRYPTO = new Key<>(CryptoService.class);

    Key<TiecodeSdk> TIECODE_SDK = new Key<>(TiecodeSdk.class);

    //图标
    String ICON_ANNOTATION_ANDROID_LIB = "ICON_ANNOTATION_ANDROID_LIB";
    String ICON_ANNOTATION_ANDROID_SOURCE = "ICON_ANNOTATION_ANDROID_SOURCE";
    String ICON_ANNOTATION_ANDROID_RESOURCES = "ICON_ANNOTATION_ANDROID_RESOURCES";
}
