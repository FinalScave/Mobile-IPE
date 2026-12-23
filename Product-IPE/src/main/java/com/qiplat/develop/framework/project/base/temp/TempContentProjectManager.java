package com.qiplat.develop.framework.project.base.temp;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectStructureService;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectFileManager;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.CodeProjectManager;
import com.rapid.api.project.structure.PSObject;

import java.io.File;

public class TempContentProjectManager extends CodeProjectManager<TempContentProject> {
    private static class Holder {
        static final TempContentProjectManager INSTANCE = new TempContentProjectManager();
    }

    public static TempContentProjectManager getInstance() {
        return Holder.INSTANCE;
    }

    private ProjectFileManager<TempContentProject> fileManager;

    private TempContentProjectManager() {
        this.fileManager = new TempStructureManager();
        Platform.getFramework().addEvent(ProjectEventKeys.LIFECYCLE, new ProjectLifecycleEvent() {
            @Override
            public void beforeLoadingProject(Project project, ProjectManager<?> manager) {

            }

            @Override
            public void afterLoadingProject(Project project, ProjectManager<?> manager) {
                if (project instanceof TempContentProject) {
                    PSObject item = ((TempContentProject) project).getFileItem();
                    ProjectStructureService structureService = Platform.getService(ProjectServiceKeys.STRUCTURE);
                    Platform.runUI(() -> {
                        structureService.determineOpenPSObject(item);
                    });
                }
            }

            @Override
            public void onCloseProject(Project project, ProjectManager<?> manager) {

            }
        });
    }

    @Override
    public String getIdentifier() {
        return "file-virtual";
    }

    @Override
    public TypeDescription getTypeDescription() {
        return new TypeDescription("TempFile", TypeDescription.LIBRARY, null);
    }

    @Override
    public ProjectFileManager<TempContentProject> getFileManager() {
        return fileManager;
    }

    @Override
    public TempContentProject newProject() {
        return null;
    }

    @Override
    public boolean isProjectDir(File dir) {
        return false;
    }
}
