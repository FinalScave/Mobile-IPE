package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.SearchService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class SearchServiceAssembler extends GlobalServiceAssembler<SearchService> {
    @Override
    public Key<SearchService> getKey() {
        return CommonServiceKeys.SEARCH;
    }
}
