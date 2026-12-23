package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.SearchEngine;
import com.rapid.api.framework.common.interaction.SearchService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * 搜索引擎扩展点激活器
 */
public class SearchEngineActivator extends ServiceRegistryActivator<SearchService, SearchEngine> {
    @Override
    public void onInstance(SearchService service, SearchEngine instance, JSONObject data) {
        service.add(instance);
    }

    @Override
    public Key<SearchService> getServiceKey() {
        return CommonServiceKeys.SEARCH;
    }
}
