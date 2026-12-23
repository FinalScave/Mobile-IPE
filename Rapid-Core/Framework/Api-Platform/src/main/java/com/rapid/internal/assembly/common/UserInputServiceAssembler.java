package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.UserInputService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class UserInputServiceAssembler extends GlobalServiceAssembler<UserInputService> {
    @Override
    public Key<UserInputService> getKey() {
        return CommonServiceKeys.USER_INPUT;
    }
}
