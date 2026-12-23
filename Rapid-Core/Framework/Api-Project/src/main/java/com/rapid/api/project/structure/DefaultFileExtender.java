package com.rapid.api.project.structure;

import android.util.ArrayMap;

import com.rapid.api.project.structure.extension.PSObjectCreationOption;
import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.framework.extension.Reducible;
import com.rapid.framework.service.AbstractService;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.collection.MapUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基础文件管理器
 */
public class DefaultFileExtender extends AbstractService
        implements FileExtender, Reducible {

    private Map<String, List<PSObjectOpeningOption>> openOptions = new ArrayMap<>();
    private Map<String, PSObjectExpansionCase> expandActions = new ArrayMap<>();
    private List<PSObjectCreationOption> fileCreationOptions = new ArrayList<>();
    private List<PSObjectFilter> filters = new ArrayList<>();

    @Override
    public void enableProjectJSONFilter() {
        addPSObjectFilter(new ProjectJSONFilter());
    }

    @Override
    public void addPSObjectOpeningOption(PSObjectOpeningOption openingOption, String... suffixes) {
        for (String suffix : suffixes) {
            if (suffix.charAt(0) == '.') {
                suffix = suffix.substring(1);
            }
            List<PSObjectOpeningOption> options = openOptions.get(suffix);
            if (options == null) {
                options = new ArrayList<>();
                options.add(openingOption);
                openOptions.put(suffix, options);
            } else {
                options.add(openingOption);
            }
        }
    }

    @Override
    public void overridePSObjectOpeningOption(String suffix, PSObjectOpeningOption openingOption) {
        List<PSObjectOpeningOption> options = openOptions.get(suffix);
        if (options == null) {
            options = new ArrayList<>();
        } else {
            options.clear();
        }
        options.add(openingOption);
        openOptions.put(suffix, options);
    }

    @Override
    public List<PSObjectOpeningOption> getPSObjectOpeningOptions(String suffix) {
        return openOptions.get(suffix);
    }

    @Override
    public void addPSObjectExpansionCase(PSObjectExpansionCase expansionCase, String... suffixes) {
        for (String suffix : suffixes) {
            if (suffix.charAt(0) == '.') {
                suffix = suffix.substring(1);
            }
            expandActions.put(suffix, expansionCase);
        }
    }

    @Override
    public PSObjectExpansionCase getPSObjectExpansionCases(String suffix) {
        return expandActions.get(suffix);
    }

    @Override
    public void addPSObjectFilter(PSObjectFilter filter) {
        filters.add(filter);
    }

    @Override
    public List<PSObjectFilter> getPSObjectFilters() {
        return filters;
    }

    @Override
    public void addPSObjectCreationOption(PSObjectCreationOption creationOption) {
        fileCreationOptions.add(creationOption);
    }

    @Override
    public List<PSObjectCreationOption> getPSObjectCreationOptions() {
        return fileCreationOptions;
    }

    @Override
    public void reduceBy(ClassLoader classLoader) {
        MapUtils.removeAll(openOptions, (arg1, arg2) -> arg2.getClass().getClassLoader() == classLoader);
        MapUtils.removeAll(expandActions, (arg1, arg2) -> arg2.getClass().getClassLoader() == classLoader);
        CollectionUtils.removeAll(fileCreationOptions, t -> t.getClass().getClassLoader() == classLoader);
        CollectionUtils.removeAll(filters, t -> t.getClass().getClassLoader() == classLoader);
    }
}
