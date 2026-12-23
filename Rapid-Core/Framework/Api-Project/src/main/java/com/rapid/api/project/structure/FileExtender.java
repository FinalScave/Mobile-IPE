package com.rapid.api.project.structure;

import com.rapid.api.project.structure.extension.PSObjectCreationOption;
import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;

import java.util.List;

/**
 * 工程文件操作方式管理器
 */
public interface FileExtender {

    /**
     * 启用project.json文件过滤器
     */
    void enableProjectJSONFilter();

    /**
     * 注册文件打开方式
     *
     * @param suffixes 文件后缀名，如.java .txt等
     * @param openingOption 打开文件的动作
     */
    void addPSObjectOpeningOption(PSObjectOpeningOption openingOption, String... suffixes);

    /**
     * 覆盖指定文件的URI打开方式
     * @param suffix 文件后缀名
     * @param openingOption 打开方式
     */
    void overridePSObjectOpeningOption(String suffix, PSObjectOpeningOption openingOption);

    /**
     * 获取指定后缀名文件的打开方式
     * @param suffix 文件后缀
     */
    List<PSObjectOpeningOption> getPSObjectOpeningOptions(String suffix);

    /**
     * 为指定后缀文件注册展开方式
     * @param suffixes 后缀名
     * @param expansionCase PSObjectExpandAction实例
     */
    void addPSObjectExpansionCase(PSObjectExpansionCase expansionCase, String... suffixes);

    /**
     * 获取指定后缀名文件的展开方式
     * @param suffix 文件后缀
     */
    PSObjectExpansionCase getPSObjectExpansionCases(String suffix);

    /**
     * 注册过滤器
     * @param filter 过滤器
     */
    void addPSObjectFilter(PSObjectFilter filter);

    /**
     * 获取文件过滤器
     */
    List<PSObjectFilter> getPSObjectFilters();

    /**
     * 注册创建文件方式
     *=
     * @param creationOption 创建文件的动作
     */
    void addPSObjectCreationOption(PSObjectCreationOption creationOption);

    /**
     * 获取新建文件方式
     */
    List<PSObjectCreationOption> getPSObjectCreationOptions();
}
