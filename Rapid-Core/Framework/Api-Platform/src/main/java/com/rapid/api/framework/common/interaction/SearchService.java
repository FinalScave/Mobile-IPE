package com.rapid.api.framework.common.interaction;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.internal.assembly.common.SearchServiceAssembler;
import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;

/**
 * 搜索功能提供器
 */
@ExtendBy(ExtensionPoints.SEARCH_ENGINE)
@AssembleBy(SearchServiceAssembler.class)
public interface SearchService extends Service, ListRegistry<SearchEngine> {
    /**
     * 进行搜索
     * @param content 欲搜索的内容
     * @param presentation 搜索的回调内容接口
     */
    void search(String content, SearchEngine.SearchPresentation presentation);

    /**
     * 获取指定类型的搜索引擎,一般用于需要使用指定搜索引擎搜索的情况
     * @param searchEngineClass 搜索引擎的Class
     * @return 对应的搜索引擎，如果没有找到，则返回null
     */
    SearchEngine findSearchEngine(Class<? extends SearchEngine> searchEngineClass);
}
