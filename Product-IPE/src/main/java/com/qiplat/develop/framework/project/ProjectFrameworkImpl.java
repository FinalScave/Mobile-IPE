package com.qiplat.develop.framework.project;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;

import com.qiplat.develop.App;
import com.qiplat.develop.framework.project.base.OpenProjectActionImpl;
import com.qiplat.develop.framework.project.base.ProjectUtils;
import com.qiplat.develop.framework.project.base.dir.DirectoryProjectManager;
import com.qiplat.develop.framework.project.component.ComponentManagerImpl;
import com.qiplat.develop.framework.project.creation.DirectProjectCreationOption;
import com.qiplat.develop.framework.project.creation.OpenDirProjectCreationOption;
import com.qiplat.develop.framework.project.file.FileMenuServiceImpl;
import com.qiplat.develop.framework.project.file.GlobalProjectFileExtender;
import com.qiplat.develop.framework.project.file.ProjectStructureServiceImpl;
import com.qiplat.develop.framework.project.lang.GlobalLanguageManager;
import com.qiplat.develop.framework.project.toolchain.ToolchainServiceImpl;
import com.qiplat.develop.page.main.IPEMain;
import com.qiplat.develop.viewmodel.project.ProjectListViewModel;
import com.rapid.api.Platform;
import com.rapid.api.Unit;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.project.ProjectActionKeys;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.primary.ProjectCreationOption;
import com.rapid.api.framework.project.primary.ProjectImportingCallback;
import com.rapid.api.framework.project.spelling.DefaultSpellingService;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.internal.unknown.UnknownProjectManager;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.rapid.api.project.preview.MigrateException;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.framework.BaseMultiFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.annotation.Internal;
import com.rapid.framework.service.Service;
import com.rapid.util.Pair;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 通常框架类
 */
public final class ProjectFrameworkImpl extends BaseMultiFramework<ProjectManager<?>>
        implements ProjectFramework {
    private List<ProjectCreationOption> createOptions = new ArrayList<>();
    private List<Pair<Project, ProjectState>> projectStateList = new ArrayList<>(1);
    private List<ProjectPreview> projectPreviews = null;

    public ProjectFrameworkImpl(Context context) {
        initialize(context);
    }

    @Override
    public List<ProjectManager<?>> getManagers() {
        return frameworks;
    }

    @Override
    public void forEachManager(Consumer<ProjectManager<?>> consumer) {
        for (ProjectManager<?> manager : frameworks) {
            consumer.accept(manager);
        }
    }

    @Override
    public <T extends Service> void withService(String identifier, Class<T> klass, Consumer<T> consumer) {
        ProjectManager<?> manager = getManager(identifier);
        if (manager == null) {
            return;
        }
        manager.withService(klass, consumer);
    }

    @Override
    public boolean hasManager(String identifier) {
        return getManager(identifier) != null;
    }

    @Override
    public boolean hasAnyManager() {
        return frameworks.size() > 0;
    }

    @Override
    public synchronized void registerManager(ProjectManager<?> manager) {
        frameworks.add(manager);
    }

    @Override
    public synchronized void removeManager(String typeId) {
        CollectionUtils.removeFirst(frameworks, new Predicate<ProjectManager<?>>() {
            @Override
            public boolean test(ProjectManager<?> manager) {
                return manager.getIdentifier().equals(typeId);
            }
        });
    }

    @Override
    public ProjectManager<?> getManager(String typeId) {
        for (ProjectManager<?> manager : frameworks) {
            if (manager.getIdentifier().equals(typeId)) {
                return manager;
            }
        }
        if (typeId.equals(DirectoryProjectManager.TYPE_ID)) {
            return DirectoryProjectManager.getInstance();
        }
        return UnknownProjectManager.getInstance();
    }

    @Override
    public ProjectManager<?> getManager(Project project) {
        if (project == null) {
            return null;
        }
        for (ProjectManager<?> manager : frameworks) {
            if (manager.newProject().getClass() == project.getClass()) {
                return manager;
            }
        }
        if (DirectoryProjectManager.getInstance().newProject().getClass() == project.getClass()) {
            return DirectoryProjectManager.getInstance();
        }
        return null;
    }

    @Override
    public ProjectManager<?> getActiveManager() {
        return Platform.getData(ProjectDataKeys.PROJECT_MANAGER);
    }

    @Override
    public ProjectManager<?> getActive() {
        return getActiveManager();
    }

    @Override
    public ProjectManager<?> identifyProject(File dir) {
        String typeId = UnknownProjectManager.TYPE_ID;
        try {
            DefaultProjectPreview preview = new DefaultProjectPreview(dir);
            typeId = preview.getTypeId();
        } catch (IOException | JSONException e) {
            // ignore
        }
        if (!UnknownProjectManager.TYPE_ID.equals(typeId)) {
            return getManager(typeId);
        }
        for (ProjectManager<?> manager : frameworks) {
                if (manager.isProjectDir(dir)) {
                    return manager;
                }
        }
        return null;
    }

    @Override
    public Project getActiveProject() {
        return Platform.getData(ProjectDataKeys.PROJECT);
    }

    public Project[] getOpenedProjects() {
        int size = projectStateList.size();
        Project[] projectsArr = new Project[size];
        for (int i = 0; i < size; i++) {
            Pair<Project, ProjectState> projectStatePair = projectStateList.get(i);
            projectsArr[i] = projectStatePair.key;
        }
        return projectsArr;
    }

    public Project[] getIsLoadingProjects() {
        List<Project> list = new ArrayList<>();
        for (int i = 0; i < projectStateList.size(); i++) {
            Pair<Project, ProjectState> projectStatePair = projectStateList.get(i);
            if (projectStatePair.value == ProjectState.LOADING) {
                list.add(projectStatePair.key);
            }
        }
        return list.toArray(new Project[0]);
    }

    @Override
    public boolean isLoading(Project project) {
        Pair<Project, ProjectState> statePair = findProjectStatePair(project);
        if (statePair != null) {
            return statePair.value == ProjectState.LOADING;
        }
        return false;
    }

    public boolean isAnyProjectLoading() {
        return getIsLoadingProjects().length > 0;
    }

    @Override
    public void closeProject(Project project) {
        project.recycle();
        Iterator<Pair<Project, ProjectState>> iterator = projectStateList.iterator();
        while (iterator.hasNext()) {
            Pair<Project, ProjectState> next = iterator.next();
            if (next.key == project) {
                next.value = ProjectState.CLOSED;
                iterator.remove();
                break;
            }
        }
    }

    @Override
    public void importProject(String path, ProjectImportingCallback callback) {
        ProjectUtils.loadBackup(Platform.getActivity(), path, callback);
    }

    @Override
    public void importProject(Uri uri, ProjectImportingCallback callback) {
        ProjectUtils.loadBackup(Platform.getActivity(), uri, callback);
    }

    @Override
    public ProjectPreview migrateProject(File sourceDir, File destDir) throws MigrateException {
        ProjectManager<?> manager = identifyProject(sourceDir);
        if (manager == null) {
            throw new MigrateException("Cannot identify project: " + sourceDir);
        }
        // 如果是从其他文件夹迁移过来，还要拷贝工程
        if (!sourceDir.equals(destDir)) {
            try {
                FileUtils.copyDir(sourceDir, destDir);
            } catch (IOException e) {
                throw new MigrateException("Copy project failed: " + e.getMessage());
            }
        }
        File projectDir = destDir;
        // 检查并创建 project.json 文件
        File propertyFile = new File(destDir, Project.FILE_PROPERTY);
        if (propertyFile.exists()) {
            //如果文件存在则读取工程名重命名文件
            try {
                String text = FileUtils.readFile(propertyFile);
                JSONObject root = new JSONObject(text);
                String name = root.getString(Project.NAME);
                File newProjectDir = new File(destDir.getParentFile(), name);
                destDir.renameTo(newProjectDir);
                projectDir = newProjectDir;
            } catch (IOException | JSONException e) {
                throw new MigrateException("Rename project failed: " + e.getMessage());
            }
        } else {
            try {
                JSONObject object = new JSONObject();
                object.put(Project.NAME, destDir.getName());
                TypeDescription typeDescription = manager.getTypeDescription();
                object.put(Project.KIND, typeDescription.getConfirmation());
                object.put(Project.TYPE, typeDescription.getName());
                object.put(Project.TYPE_ID, manager.getIdentifier());
                String content = object.toString(4);
                FileUtils.writeFile(content, propertyFile);
            } catch (Exception e) {
                throw new MigrateException("Write project info failed: " + e.getMessage());
            }
        }
        try {
            return new DefaultProjectPreview(projectDir);
        } catch (IOException | JSONException e) {
            throw new MigrateException(e);
        }
    }

    @Override
    public void scanProjectPreviews() {
        this.projectPreviews = new ArrayList<>();
        String projectsDirPath = Platform.getSystemPath().getPublicPath(PublicPath.PROJECTS);
        File projectsDir = new File(projectsDirPath);
        if (!projectsDir.exists()) {
            return;
        }
        File[] files = projectsDir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory() && new File(file, Project.FILE_PROPERTY).exists()) {
                try {
                    projectPreviews.add(new DefaultProjectPreview(file));
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public List<ProjectPreview> getProjectPreviews() {
        if (projectPreviews == null) {
            scanProjectPreviews();
        }
        return projectPreviews;
    }

    @Override
    public void addProjectPreview(ProjectPreview projectPreview) {
        if (projectPreviews == null) {
            scanProjectPreviews();
        }
        projectPreviews.add(0, projectPreview);

        Activity activity = Platform.getActivity();
        if (activity instanceof IPEMain) {
            ProjectListViewModel viewModel = ((IPEMain) activity).getViewModel(ProjectListViewModel.class);
            viewModel.projectPreviews.insertElement(0, projectPreview);
        }
    }

    @Override
    public List<ProjectCreationOption> getProjectCreationOptions() {
        return createOptions;
    }

    @Override
    public void addProjectCreationOption(ProjectCreationOption creationOption) {
        createOptions.add(creationOption);
    }

    @Override
    public void dispose() {
        createOptions.clear();
        createOptions = null;
    }

    @Override
    public String getIdentifier() {
        return Unit.PROJECT.name;
    }

    @Internal
    public void initialize(Context context) {
        Rapid framework = App.CORE;

        framework.registerAction(ProjectActionKeys.OPEN_PROJECT, new OpenProjectActionImpl());
        // 编程语言
        framework.registerService(ProjectServiceKeys.LANGUAGE, new GlobalLanguageManager());
        framework.registerService(ProjectServiceKeys.SPELLING_CHECKER, new DefaultSpellingService());
        //项目结构
        framework.registerService(ProjectServiceKeys.STRUCTURE, new ProjectStructureServiceImpl());
        //项目文件类型
        framework.registerService(ProjectServiceKeys.FILE_EXTENSION, new GlobalProjectFileExtender());
        //文件菜单
        framework.registerService(ProjectServiceKeys.FILE_MENU, new FileMenuServiceImpl());
        //组件管理
        framework.registerService(ProjectServiceKeys.COMPONENT, new ComponentManagerImpl());
        framework.registerService(ProjectServiceKeys.TOOLCHAIN, new ToolchainServiceImpl(context));

        //项目创建方式
        addProjectCreationOption(new DirectProjectCreationOption());
        addProjectCreationOption(new OpenDirProjectCreationOption());
    }

    @Internal
    public void setProjectState(Project project, ProjectState state) {
        Pair<Project, ProjectState> existsProjectStatePair = findProjectStatePair(project);
        if (existsProjectStatePair == null) {
            Pair<Project, ProjectState> projectStatePair = Pair.of(project, state);
            projectStateList.add(projectStatePair);
        } else {
            existsProjectStatePair.setValue(state);
        }
    }

    private Pair<Project, ProjectState> findProjectStatePair(Project project) {
        for (Pair<Project, ProjectState> projectStatePair : projectStateList) {
            if (projectStatePair.key == project) {
                return projectStatePair;
            }
        }
        return null;
    }

    public enum ProjectState {
        CLOSED,
        OPENED,
        LOADING,
        ACTIVE
    }
}
