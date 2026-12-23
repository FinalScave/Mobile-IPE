package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class HyperLinkServiceAssembler extends GlobalServiceAssembler<HyperLinkService> {

    @Override
    public Key<HyperLinkService> getKey() {
        return CommonServiceKeys.HYPER_LINK;
    }
}
