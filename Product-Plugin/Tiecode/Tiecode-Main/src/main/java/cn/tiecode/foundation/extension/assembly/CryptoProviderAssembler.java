package cn.tiecode.foundation.extension.assembly;

import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

import cn.tiecode.api.TiecodeApiKeys;
import cn.tiecode.api.provider.CryptoService;

public class CryptoProviderAssembler extends GlobalServiceAssembler<CryptoService> {
    @Override
    public Key<CryptoService> getKey() {
        return TiecodeApiKeys.PROVIDER_CRYPTO;
    }
}
