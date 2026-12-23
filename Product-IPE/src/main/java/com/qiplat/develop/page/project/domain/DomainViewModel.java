package com.qiplat.develop.page.project.domain;

import android.os.Handler;
import android.os.Looper;

import com.qiplat.develop.R;
import com.qiplat.develop.framework.project.ProjectFrameworkImpl;
import com.qiplat.develop.framework.project.component.ProjectComponentUtil;
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver;
import com.rapid.android.ui.lifecycle.LiveData;
import com.rapid.android.ui.lifecycle.RapidViewModel;
import com.rapid.api.framework.domain.DomainActionKeys;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.component.running.RunConfiguration;
import com.rapid.api.project.component.running.RunManager;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationAction;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.extension.annotation.Import;
import com.rapid.util.TypeUtils;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.function.Consumer;

import java.util.List;

public class DomainViewModel extends RapidViewModel {
    public enum LoadingState {
        BEFORE,
        ING,
        AFTER
    }

    public static class BannerWrapper {
        NotificationLevel level;
        Banner banner;

        public BannerWrapper(NotificationLevel level, Banner banner) {
            this.level = level;
            this.banner = banner;
        }
    }

    public LiveData<String> runConfigName = new LiveData<>(null);
    public LiveData<BannerWrapper> showBanner = new LiveData<>(null);
    public LiveData<Boolean> isProjectBuilding = new LiveData<>(false);
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    @Import
    private Logger logger;
    private Project project;
    private ProjectManager<?> projectManager;
    private boolean isLoadingError;
    private final ProjectManager.LoadingPresentation presentation = new ProjectManager.LoadingPresentation() {
        @Override
        public void showBanner(NotificationLevel level, Banner banner) {
            showBanner.postValue(new BannerWrapper(level, banner));
        }

        @Override
        public void onSuccess() {
            isLoadingError = false;
            showBanner.postValue(null);
        }

        @Override
        public void onFailure(Throwable e) {
            isLoadingError = true;
            logger.trace(e);
            showBanner.postValue(makeLoadingErrorBanner(e.getMessage(), reloadAction));
        }
    };
    private final NotificationAction reloadAction = new NotificationAction() {
        @Override
        public String getTitle() {
            return getString(R.string.tip_project_loading_failed_refresh);
        }

        @Override
        public void perform(DataHolder arg) {
            BackgroundTask.getInstance().execute(() -> {
                projectManager.load(TypeUtils.cast(project), presentation);
            });
        }
    };

    public void openProject(Project project, ProjectManager<?> projectManager, Consumer<LoadingState> consumer) {
        this.project = project;
        this.projectManager = projectManager;
        showBanner.setValue(makeProjectLoadingBanner());
        ProjectFrameworkImpl projectFramework = (ProjectFrameworkImpl) getProjectFramework();
        // 设置Project状态
        projectFramework.setProjectState(project, ProjectFrameworkImpl.ProjectState.LOADING);
        // 载入工程
        BackgroundTask.getInstance().execute(() -> {
            // 为Project注册当前平台的组件
            ProjectComponentUtil.injectPlatformComponents(project);

            getFramework().dispatchEvent(ProjectEventKeys.LIFECYCLE, e -> {
                e.beforeLoadingProject(project, projectManager);
            });
            consumer.accept(LoadingState.BEFORE);
            project.prepare();
            projectManager.load(TypeUtils.cast(project), presentation);
            ProjectComponentUtil.loadComponents(project);
            // 无论载入成功还是失败，都开始工作
            startWork(consumer);
        });
    }

    public void closeProject() {
        LanguageEngineDriver.getInstance().closeProject();
        getFramework().dispatchEvent(ProjectEventKeys.LIFECYCLE, event -> {
            event.onCloseProject(project, projectManager);
        });
        // 通知Project组件工程关闭
        ProjectComponentUtil.didCloseProject(project);

        // 保存Project组件状态
        ProjectComponentUtil.persistComponents(project);
        getProjectFramework().closeProject(project);
        ContextFramework framework = getFramework();
        framework.removeData(ProjectDataKeys.PROJECT);
        framework.removeData(ProjectDataKeys.PROJECT_MANAGER);
    }

    public void runProject() {
        project.withComponent(RunManager.class, runManager -> {
            RunConfiguration configuration = runManager.getActiveRunConfiguration();
            if (configuration == null) {
                return;
            }
            configuration.prepare(autoShowLog -> {
                isProjectBuilding.setValue(true);
                if (autoShowLog) {
                    getFramework().performAction0(DomainActionKeys.OPEN_BUILD_LOG_PAGE);
                }
                runProjectInternal(configuration);
            });
        });
    }

    private void runProjectInternal(RunConfiguration configuration) {
        configuration.run(new RunConfiguration.ResultPresentation() {
            @Override
            public void onSuccess() {
                isProjectBuilding.postValue(false);
            }

            @Override
            public void onFailure() {
                isProjectBuilding.postValue(false);
            }
        });
    }

    private void startWork(Consumer<LoadingState> consumer) {
        ProjectFrameworkImpl projectFramework = (ProjectFrameworkImpl) getProjectFramework();
        projectFramework.setProjectState(project, ProjectFrameworkImpl.ProjectState.OPENED);

        if (!isLoadingError) {
            Banner banner = new Banner(
                    "initLanguageEngine",
                    getString(R.string.tip_project_loading_language_engine),
                    true
            );
            showBanner.postValue(new BannerWrapper(NotificationLevel.INFO, banner));
            LanguageEngineDriver.getInstance().openProject(
                    mainHandler,
                    project,
                    getService(ProjectServiceKeys.LANGUAGE)
            );
            showBanner.postValue(null);
        }
        consumer.accept(LoadingState.AFTER);
        initRunConfig();
        ProjectComponentUtil.didOpenProject(project);
        logger.info("Loading project finished");
        getFramework().dispatchEvent(ProjectEventKeys.LIFECYCLE, e -> {
            e.afterLoadingProject(project, projectManager);
        });
    }

    private void initRunConfig() {
        RunManager runManager = project.getComponent(RunManager.class);
        if (runManager == null) {
            return;
        }
        runManager.setObserver(configuration -> {
            if (configuration == null) {
                runConfigName.postValue(getString(R.string.text_project_run_config_null));
            } else {
                runConfigName.postValue(configuration.getName());
            }
        });
        RunConfiguration activeRunConfiguration = runManager.getActiveRunConfiguration();
        if (activeRunConfiguration == null) {
            List<RunConfiguration> configurations = runManager.getRunConfigurations();
            if (!CollectionUtils.isEmpty(configurations)) {
                runManager.setActiveRunConfiguration(configurations.get(0));
            } else {
                runConfigName.postValue(getString(R.string.text_project_run_config_null));
            }
        } else {
            runConfigName.postValue(activeRunConfiguration.getName());
        }
    }

    private BannerWrapper makeProjectLoadingBanner() {
        Banner banner = new Banner(
                "loadingProject", getString(R.string.tip_project_loading), true);
        return new BannerWrapper(NotificationLevel.INFO, banner);
    }

    private BannerWrapper makeLoadingErrorBanner(String msg, NotificationAction action) {
        Banner banner = new Banner("loadingError", msg, new NotificationAction[]{action});
        return new BannerWrapper(NotificationLevel.ERROR, banner);
    }
}
