package com.rapid.api.framework.common.interaction;

/**
 * 搜索引擎，提供搜索内容
 */
public interface SearchEngine {
    void search(String content, SearchPresentation presentation);

    interface SearchPresentation {
        void addItem(SearchableItem item);
    }
}
