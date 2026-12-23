package com.qiplat.develop.framework.project.file;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.file.DefaultOpeningOption;
import com.rapid.api.framework.project.file.DefaultProjectFileExtender;
import com.rapid.api.project.ProjectFileManager;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.structure.FileExtender;
import com.rapid.api.project.structure.extension.PSObjectCreationForm;
import com.rapid.api.project.structure.extension.PSObjectCreationOption;
import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.extension.Reducible;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.function.Consumer;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 全局文件类型管理器
 */
public class GlobalProjectFileExtender extends DefaultProjectFileExtender {

    public GlobalProjectFileExtender() {
        addPSObjectCreationOption(new DefaultFileCreationOption());
        addPSObjectOpeningOption(
                DefaultOpeningOption.INSTANCE,
                "txt", "json", "csml", "xml", "gitignore", "properties", "log"
        );
    }

    private FileExtender getProjectFileExtender() {
        ProjectManager<?> manager = Platform.getProjectFramework().getActiveManager();
        if (manager == null) {
            return null;
        }
        return manager.getFileManager();
    }

    @Override
    public List<PSObjectOpeningOption> getPSObjectOpeningOptions(String suffix) {
        List<PSObjectOpeningOption> openOptions = super.getPSObjectOpeningOptions(suffix);
        FileExtender provider = getProjectFileExtender();
        if (provider != null) {
            List<PSObjectOpeningOption> projectOptions = provider.getPSObjectOpeningOptions(suffix);
            return CollectionUtils.combineLists(openOptions, projectOptions);
        }
        return openOptions;
    }

    @Override
    public PSObjectExpansionCase getPSObjectExpansionCases(String suffix) {
        FileExtender provider = getProjectFileExtender();
        if (provider != null) {
            PSObjectExpansionCase expandAction = provider.getPSObjectExpansionCases(suffix);
            if (expandAction != null) {
                return expandAction;
            }
        }
        return super.getPSObjectExpansionCases(suffix);
    }

    @Override
    public List<PSObjectFilter> getPSObjectFilters() {
        List<PSObjectFilter> filters = super.getPSObjectFilters();
        FileExtender provider = getProjectFileExtender();
        if (provider != null) {
            List<PSObjectFilter> projectFilters = provider.getPSObjectFilters();
            return CollectionUtils.combineLists(filters, projectFilters);
        }
        return filters;
    }

    @Override
    public List<PSObjectCreationOption> getPSObjectCreationOptions() {
        List<PSObjectCreationOption> options = super.getPSObjectCreationOptions();
        FileExtender provider = getProjectFileExtender();
        if (provider != null) {
            List<PSObjectCreationOption> projectOptions = provider.getPSObjectCreationOptions();
            return CollectionUtils.combineLists(options, projectOptions);
        }
        return options;
    }

    @Override
    public void reduceBy(ClassLoader classLoader) {
        super.reduceBy(classLoader);
        Platform.getProjectFramework().forEachManager(projectManager -> {
            ProjectFileManager<?> fileManager = projectManager.getFileManager();
            if (fileManager instanceof Reducible) {
                ((Reducible) fileManager).reduceBy(classLoader);
            }
        });
    }

    static class DefaultFileCreationOption implements PSObjectCreationOption {
        @Override
        public String getName() {
            return "新建文件";
        }

        @Override
        public void create(PSCheckedNewChildObject parent, Form form, OnCreatePSObjectListener listener) {
            File dir = ((PSFile) parent).getFile();
            String name = PSObjectCreationForm.getFileName(form);
            File file = new File(dir, name);
            try {
                if (file.createNewFile()) {
                    listener.onSuccess(new PSFile(file));
                } else {
                    listener.onFail("创建失败");
                }
            } catch (IOException e) {
                e.printStackTrace();
                listener.onFail("创建失败");
            }
        }
    }
}
