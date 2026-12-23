package com.qiplat.develop.framework.common.interaction;

import com.rapid.api.framework.common.interaction.SearchEngine;
import com.rapid.api.framework.common.interaction.SearchService;
import com.rapid.framework.data.registry.DefaultListRegistry;

public class SearchServiceImpl extends DefaultListRegistry<SearchEngine> implements SearchService {

    public SearchServiceImpl() {
        // 默认添加工程的搜索引擎
        add(new ProjectSearchEngine());
        // 默认添加命令搜索引擎
        add(new CommandSearchEngine());
    }

    @Override
    public void search(String content, SearchEngine.SearchPresentation presentation) {
        for (SearchEngine engine : list) {
            engine.search(content, presentation);
        }
    }

    @Override
    public SearchEngine findSearchEngine(Class<? extends SearchEngine> searchEngineClass) {
        for (SearchEngine searchEngine : list) {
            if (searchEngine.getClass() == searchEngineClass) {
                return searchEngine;
            }
        }
        return null;
    }
}
