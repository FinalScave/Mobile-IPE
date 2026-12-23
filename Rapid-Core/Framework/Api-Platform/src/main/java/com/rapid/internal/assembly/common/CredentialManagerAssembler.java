package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class CredentialManagerAssembler extends GlobalServiceAssembler<CredentialManager> {
    @Override
    public Key<CredentialManager> getKey() {
        return CommonServiceKeys.CREDENTIAL;
    }
}
