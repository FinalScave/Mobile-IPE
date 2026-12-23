package com.rapid.api.project.service;

import android.util.ArrayMap;

import com.rapid.api.framework.project.lang.OperatorProvider;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.lang.factory.LanguageFactory;
import com.rapid.framework.annotation.Desc;
import com.rapid.framework.extension.Reducible;
import com.rapid.framework.service.AbstractService;
import com.rapid.util.Pair;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.collection.MapUtils;
import com.rapid.util.function.Consumer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基础语言管理器
 *
 * @author Scave
 */
public class DefaultLanguageManager extends AbstractService implements LanguageManager, Reducible {
    private List<LanguageFactory> languageFactories = new ArrayList<>();
    private Map<@Desc("Language ID") String, LanguageEngine> languageEngineMap = new ArrayMap<>();
    private Map<@Desc("Language ID") String, OperatorProvider> operatorProviderMap = new ArrayMap<>();

    @Override
    public void registerLanguageFactory(LanguageFactory factory) {
        languageFactories.add(factory);
    }

    @Override
    public void removeLanguageFactory(String languageId) {
        CollectionUtils.removeAll(languageFactories, factory -> {
            return factory.getLanguageId().equals(languageId);
        });
    }

    @Override
    public LanguageFactory findLanguageFactory(String fileType) {
        if (!fileType.isEmpty() && fileType.charAt(0) == '.') {
            fileType = fileType.substring(1);
        }
        String finalFileType = fileType;
        return CollectionUtils.findFirst(
                languageFactories,
                factory -> {
                    String associateFileType = factory.getAssociateFileType();
                    if (associateFileType.charAt(0) == '.') {
                        associateFileType = associateFileType.substring(1);
                    }
                    return associateFileType.equals(finalFileType);
                }
        );
    }

    @Override
    public LanguageFactory getLanguageFactory(String languageId) {
        return CollectionUtils.findFirst(languageFactories, factory -> factory.getLanguageId().equals(languageId));
    }

    @Override
    public void registerEngine(String languageId, LanguageEngine engine) {
        languageEngineMap.put(languageId, engine);
    }

    @Override
    public LanguageEngine getEngine(String languageId) {
        return languageEngineMap.get(languageId);
    }

    @Override
    public LanguageEngine getEngine(Language language) {
        return languageEngineMap.get(language.getId());
    }

    @Override
    public LanguageEngine getEngineByExtension(String extension) {
        LanguageFactory factory = findLanguageFactory(extension);
        if (factory == null) {
            return null;
        }
        return getEngine(factory.getLanguageId());
    }

    @Override
    public void forEachEngine(Consumer<LanguageEngine> consumer) {
        for (Map.Entry<String, LanguageEngine> entry : languageEngineMap.entrySet()) {
            consumer.accept(entry.getValue());
        }
    }

    @Override
    public void forEachLanguageWithEngine(Consumer<Pair<@Desc("LanguageId") String, LanguageEngine>> consumer) {
        for (Map.Entry<String, LanguageEngine> entry : languageEngineMap.entrySet()) {
            consumer.accept(new Pair<>(entry.getKey(), entry.getValue()));
        }
    }

    @Override
    public Map<String, LanguageEngine> getEnginesMap() {
        return languageEngineMap;
    }

    @Override
    public void registerOperatorProvider(String languageId, OperatorProvider operatorProvider) {
        operatorProviderMap.put(languageId, operatorProvider);
    }

    @Override
    public OperatorProvider getOperatorProvider(String languageId) {
        return operatorProviderMap.get(languageId);
    }

    @Override
    public OperatorProvider getOperatorProvider(Language language) {
        return getOperatorProvider(language.getId());
    }

    @Override
    public void dispose() {
        languageFactories.clear();
        languageFactories = null;
        languageEngineMap.clear();
        languageEngineMap = null;
    }

    @Override
    public void reduceBy(ClassLoader classLoader) {
        CollectionUtils.removeAll(languageFactories,
                languageFactory -> languageFactory.getClass().getClassLoader() == classLoader);
        MapUtils.removeAll(languageEngineMap,
                (arg1, arg2) -> arg2.getClass().getClassLoader() == classLoader);
    }
}
