package com.qiplat.develop.framework.project.lang;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.lang.OperatorProvider;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.lang.factory.LanguageFactory;
import com.rapid.api.project.CodeProjectManager;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.service.DefaultLanguageManager;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.annotation.Desc;
import com.rapid.util.Pair;
import com.rapid.util.collection.MapUtils;
import com.rapid.util.function.Consumer;

import java.net.URI;
import java.util.Map;

/**
 * 基础项目语言管理器
 *
 * @author Scave
 */
public class GlobalLanguageManager extends DefaultLanguageManager {

    private LanguageManager getProjectLanguages() {
        ProjectManager<?> manager = Platform.getProjectFramework().getActiveManager();
        if (manager == null) {
            return null;
        }
        return manager.getService(LanguageManager.class);
    }

    @Override
    public LanguageFactory findLanguageFactory(String fileType) {
        LanguageManager provider = getProjectLanguages();
        if (provider != null) {
            LanguageFactory factory = provider.findLanguageFactory(fileType);
            if (factory != null) {
                return factory;
            }
        }
        return super.findLanguageFactory(fileType);
    }

    @Override
    public LanguageFactory getLanguageFactory(String languageId) {
        LanguageManager provider = getProjectLanguages();
        if (provider != null) {
            LanguageFactory factory = provider.getLanguageFactory(languageId);
            if (factory != null) {
                return factory;
            }
        }
        return super.getLanguageFactory(languageId);
    }

    @Override
    public LanguageEngine getEngine(String languageId) {
        LanguageManager provider = getProjectLanguages();
        if (provider != null) {
            LanguageEngine engines = provider.getEngine(languageId);
            if (engines != null) {
                return engines;
            }
        }
        return super.getEngine(languageId);
    }

    @Override
    public LanguageEngine getEngine(Language language) {
        LanguageManager provider = getProjectLanguages();
        if (provider != null) {
            LanguageEngine engines = provider.getEngine(language);
            if (engines != null) {
                return engines;
            }
        }
        return super.getEngine(language);
    }

    @Override
    public LanguageEngine getEngineByExtension(String extension) {
        LanguageManager provider = getProjectLanguages();
        if (provider != null) {
            LanguageEngine engines = provider.getEngineByExtension(extension);
            if (engines != null) {
                return engines;
            }
        }
        return super.getEngineByExtension(extension);
    }

    @Override
    public void forEachEngine(Consumer<LanguageEngine> consumer) {
        LanguageManager projectLanguages = getProjectLanguages();
        if (projectLanguages != null) {
            projectLanguages.forEachEngine(consumer);
        }
        super.forEachEngine(consumer);
    }

    @Override
    public void forEachLanguageWithEngine(Consumer<Pair<@Desc("LanguageId") String, LanguageEngine>> consumer) {
        LanguageManager projectLanguages = getProjectLanguages();
        if (projectLanguages != null) {
            projectLanguages.forEachLanguageWithEngine(consumer);
        }
        super.forEachLanguageWithEngine(consumer);
    }

    @Override
    public Map<String, LanguageEngine> getEnginesMap() {
        Map<String, LanguageEngine> enginesMap = super.getEnginesMap();
        LanguageManager provider = getProjectLanguages();
        if (provider != null) {
            Map<String, LanguageEngine> projectEngines = provider.getEnginesMap();
            return MapUtils.combineMaps(enginesMap, projectEngines);
        }
        return enginesMap;
    }

    @Override
    public OperatorProvider getOperatorProvider(Language language) {
        LanguageManager projectLanguages = getProjectLanguages();
        if (projectLanguages != null) {
            return projectLanguages.getOperatorProvider(language);
        }
        return super.getOperatorProvider(language);
    }

    @Override
    public OperatorProvider getOperatorProvider(String languageId) {
        LanguageManager projectLanguages = getProjectLanguages();
        if (projectLanguages != null) {
            return projectLanguages.getOperatorProvider(languageId);
        }
        return super.getOperatorProvider(languageId);
    }
}
