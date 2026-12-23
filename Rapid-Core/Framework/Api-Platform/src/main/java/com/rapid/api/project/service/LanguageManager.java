package com.rapid.api.project.service;

import com.rapid.api.Unit;
import com.rapid.api.framework.project.lang.OperatorProvider;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.internal.assembly.domain.LanguageServiceAssembler;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;
import com.rapid.framework.annotation.Desc;
import com.rapid.framework.annotation.MultiUnitInstance;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.util.Pair;
import com.rapid.util.function.Consumer;

import java.util.Map;

/**
 * 编程语言管理器服务
 * 该类采用变种双亲委派机制，如果在当前工程的LanguageService中找不到指定的语言，则会在全局的LanguageService中进行搜寻
 * @author Scave
 */
@ExtendBy({
        ExtensionPoints.LANGUAGE_FACTORY,
        ExtensionPoints.LANGUAGE_ENGINE,
        ExtensionPoints.LANGUAGE_OPERATOR,
})
@AssembleBy(LanguageServiceAssembler.class)
@MultiUnitInstance({Unit.Ids.PROJECT, Unit.Ids.GLOBAL})
public interface LanguageManager extends Service {

    /**
     * 注册语言
     * @param factory 语言
     */
    void registerLanguageFactory(LanguageFactory factory);

    /**
     * 移除语言
     */
    void removeLanguageFactory(String languageId);

    /**
     * 根据文件类型查找语言
     * @param fileType 文件后缀名
     */
    LanguageFactory findLanguageFactory(String fileType);

    /**
     * 根据语言ID查找语言
     * @param languageId 语言ID
     */
    LanguageFactory getLanguageFactory(String languageId);

    /**
     * 注册代码服务引擎
     * @param languageId 语言ID
     * @param engine 代码服务引擎集
     */
    void registerEngine(String languageId, LanguageEngine engine);

    /**
     * 查找语言服务
     * @param languageId 语言ID
     */
    LanguageEngine getEngine(String languageId);

    /**
     * 查找语言服务
     * @param language 语言
     */
    LanguageEngine getEngine(Language language);

    /**
     * 通过文件后缀名查找语言服务
     * @param extension 文件后缀名
     */
    LanguageEngine getEngineByExtension(String extension);

    /**
     * 遍历所有语言服务引擎
     * @param consumer 回调
     */
    void forEachEngine(Consumer<LanguageEngine> consumer);

    /**
     * 遍历所有语言服务引擎
     * @param consumer 回调
     */
    void forEachLanguageWithEngine(Consumer<Pair<@Desc("LanguageId") String, LanguageEngine>> consumer);

    /**
     * 获取所有语言服务
     */
    Map<@Desc("Language ID") String, LanguageEngine> getEnginesMap();

    /**
     * 注册对应语言的符号栏提供器
     * @param languageId 语言ID
     * @param operatorProvider 符号栏提供器
     */
    void registerOperatorProvider(String languageId, OperatorProvider operatorProvider);

    /**
     * 查找符号栏提供器
     * @param languageId 语言ID
     */
    OperatorProvider getOperatorProvider(String languageId);

    /**
     * 查找符号栏提供器
     * @param language 语言
     */
    OperatorProvider getOperatorProvider(Language language);
}
