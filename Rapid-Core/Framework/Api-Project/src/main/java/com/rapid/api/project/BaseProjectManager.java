package com.rapid.api.project;

import com.rapid.api.project.menu.DefaultProjectMenuRegistry;
import com.rapid.api.project.menu.ProjectMenuRegistry;
import com.rapid.framework.Rapid;
import com.rapid.framework.ServiceIntegratedFramework;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.zip.ZipUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 通用工程管理器基础抽象类
 *
 * @author Scave
 */
public abstract class BaseProjectManager<T extends Project> extends ServiceIntegratedFramework
        implements ProjectManager<T> {
    protected List<Template<T>> templates;
    protected ProjectMenuRegistry menuRegistry;

    protected ProjectFileManager<T> fileManager;

    public BaseProjectManager() {
        this.menuRegistry = new DefaultProjectMenuRegistry();
        this.fileManager = new DefaultProjectFileManager<>();
    }

    @Override
    public Template<T> getTemplate(int index) {
        if (templates == null) {
            return null;
        }
        return templates.get(index);
    }

    @Override
    public int getTemplateCount() {
        if (templates == null) {
            return 0;
        }
        return templates.size();
    }

    @Override
    public List<Template<T>> getTemplates() {
        return this.templates;
    }

    @Override
    public void addTemplate(Template<T> newTemplate) {
        if (newTemplate == null) {
            return;
        }
        if (templates == null) {
            templates = new ArrayList<>();
        }
        if (CollectionUtils.hasAny(templates, template -> template.getName().equals(newTemplate.getName()))) {
            return;
        }
        templates.add(newTemplate);
    }

    @Override
    public void removeTemplate(String name) {
        if (templates == null) {
            return;
        }
        CollectionUtils.removeFirst(templates, template -> template.getName().equals(name));
    }

    @Override
    public ProjectMenuRegistry getMenuRegistry() {
        return menuRegistry;
    }

    @Override
    public void load(T project, LoadingPresentation presentation) {
        try {
            Thread.sleep(600);
        } catch (InterruptedException ignore) {
        }
        presentation.onSuccess();
    }

    @Override
    public ProjectFileManager<T> getFileManager() {
        return fileManager;
    }

    @Override
    public void delete(T project) {
        FileUtils.delete(project.getProjectDir());
    }

    @Override
    public String backup(T project) {
        String backupDirPath = Rapid.getInstance().getSystemPath().getBackupPath();
        File backupDir = new File(backupDirPath);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        File projectDir = project.getProjectDir();
        if (projectDir.exists()) {
            try {
                File[] files = projectDir.listFiles();
                if (files != null) {
                    String path = backupDirPath + File.separator + project.getName() + SOURCE_ZIP_SUFFIX;
                    ZipUtils.zipFiles(Arrays.asList(files), path);
                    return path;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}