package com.qiplat.develop.page.project.domain;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.GravityInt;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.qiplat.develop.R;
import com.qiplat.develop.framework.domain.page.V1BuildLogPage;
import com.qiplat.develop.framework.project.ProjectFrameworkImpl;
import com.qiplat.develop.framework.project.component.ProjectComponentUtil;
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver;
import com.qiplat.develop.page.project.domain.content.BodyPartial;
import com.qiplat.develop.page.project.domain.menu.DomainMenuLayout;
import com.qiplat.develop.page.project.domain.side.BottomPartial;
import com.qiplat.develop.page.project.domain.side.LeftPartial;
import com.qiplat.develop.page.project.domain.side.RightPartial;
import com.qiplat.develop.page.project.domain.side.ToolPageFragment;
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.qiplat.open.ui.widget.input.QiTextArrowButton;
import com.rapid.android.ui.widget.menu.DynamicActionMenuManager;
import com.rapid.android.ui.widget.notification.NotificationFloatView;
import com.rapid.api.Platform;
import com.rapid.api.component.page.code.DomainPage;
import com.rapid.api.component.page.code.ProjectStructurePage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.framework.domain.DomainActionKeys;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.DomainEditMenuService;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.component.running.RunConfiguration;
import com.rapid.api.project.component.running.RunManager;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.Notification;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.data.notification.NotificationManager;

import java.util.List;

/**
 * 因为top bar业务逻辑简单，直接在此页面操作，其余的组件去Fragment里写
 *
 * @description 代码界面
 */
public class Domain extends AbstractDomain implements DomainPage {
    private DomainViewModel viewModel;
    private BodyPartial bodyPartial = new BodyPartial();
    private LeftPartial leftPartial = new LeftPartial();
    private RightPartial rightPartial = new RightPartial();
    private BottomPartial bottomPartial = new BottomPartial();

    private DrawerLayout drawerLayout;
    private AppCompatImageView leftMenuBtn;
    private AppCompatImageView titleIconView;
    private QiTextArrowButton runConfigView;
    private AppCompatImageView runButton;
    private ProgressBar runProgressBar;
    private AppCompatImageView undoBtn;
    private AppCompatImageView editBtn;
    private AppCompatImageView rightMenuBtn;
    private NotificationFloatView notificationFloatView;
    private DomainMenuService domainMenuService;
    private DomainEditMenuService editMenuService;
    private DynamicActionMenuManager<DataHolder> domainMenuManager;
    private DynamicActionMenuManager<Window> editMenuManager;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    /*private GCWatcher.GCListener gcListener = (time, freeMemory) -> {
        int freeMemoryMb = (int) (freeMemory / (1024 * 1024));
        logger.info(LogCategory.APP, getString(R.string.text_system_gc_tip, time, freeMemoryMb));
    };*/
    private NotificationManager.NotificationListener notificationListener = new NotificationManager.NotificationListener() {
        @Override
        public void onFire(NotificationLevel level, Notification notification) {
            notificationFloatView.fire(level, notification);
        }

        @Override
        public void onClearAll() {
            notificationFloatView.clearAll();
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.viewModel = getViewModel(DomainViewModel.class);
        ProjectFrameworkImpl projectFramework = (ProjectFrameworkImpl) getProjectFramework();
        projectFramework.setProjectState(project, ProjectFrameworkImpl.ProjectState.ACTIVE);
        this.domainMenuService = getService(DomainServiceKeys.MENU);
        this.editMenuService = getService(DomainServiceKeys.EDIT_MENU);

        this.initialize(R.layout.activity_domain, R.string.title_domain);
        // 初始化fragment
        initPartialPages();
        // 初始化工具页
        initToolPages();
        //打开工程
        openProject();
        // 监听GC
        //GCWatcher.addGCListener(gcListener);
        // Notification
        Platform.getNotificationManager().addNotificationListener(notificationListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ContextFramework framework = getFramework();
        framework.removeData(ProjectDataKeys.PROJECT);
        framework.removeData(ProjectDataKeys.PROJECT_MANAGER);
        //GCWatcher.removeGCListener(gcListener);
        Platform.getNotificationManager().removeNotificationListener(notificationListener);
    }

    @SuppressWarnings({"all"})
    @Override
    public void onBackPressed() {
        // 工具页没关闭的情况下先关闭工具页
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return;
        }
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
            return;
        }
        if (bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_HIDDEN) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
            return;
        }
        // 如果工程还在loading，禁止退出
        ProjectFramework projectFramework = getProjectFramework();
        if (projectFramework.isLoading(project)) {
            Toast.makeText(this, "工程正在加载，请勿退出", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!bodyPartial.onBackPressed()) {
            return;
        }
        leftPartial.onCloseProject(project, projectManager);
        rightPartial.onCloseProject(project, projectManager);
        bottomPartial.onCloseProject(project, projectManager);
        viewModel.closeProject();
        Platform.getNotificationManager().removeNotificationListener(notificationListener);
        setResult(Activity.RESULT_OK);
        this.mFinish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            LanguageEngineDriver.getInstance().syncLocalStatistics();
        } catch (Exception ignore) {
        }
    }

    private void initPartialPages() {
        buildPartial(R.id.code_fragment_body, bodyPartial);
        buildPartial(R.id.code_fragment_left, leftPartial);
        buildPartial(R.id.code_fragment_right, rightPartial);
        buildPartial(R.id.code_fragment_bottom, bottomPartial);
    }

    private void initToolPages() {
        DomainPageService domainPageService = getService(DomainServiceKeys.PAGE);
        List<ToolPage> toolPages = domainPageService.createToolPages(project, projectManager);
        for (ToolPage toolPage : toolPages) {
            toolPage.attachContext(this);
            switch (toolPage.getAnchor()) {
                case LEFT:
                    leftPartial.addPage(toolPage);
                    break;
                case RIGHT:
                    rightPartial.addPage(toolPage);
                    break;
                case BOTTOM, BOTTOM_EXPANDED:
                    bottomPartial.addPage(toolPage);
                    break;
            }
        }
    }

    @Override
    protected void initViews() {
        drawerLayout = findViewById(R.id.code_drawerLayout);
        leftMenuBtn = findViewById(R.id.top_left_menu);
        titleIconView = findViewById(R.id.top_left_title_icon);
        runConfigView = findViewById(R.id.code_top_run_config);
        runButton = findViewById(R.id.top_run_btn);
        runProgressBar = findViewById(R.id.top_run_progress);
        undoBtn = findViewById(R.id.top_undo);
        editBtn = findViewById(R.id.top_edit);
        rightMenuBtn = findViewById(R.id.top_right_menu);
        notificationFloatView = findViewById(R.id.domain_float_notifications);
        notificationFloatView.setAutoDismissTime(3000);
        bottomSheetBehavior = BottomSheetBehavior.from(findViewById(R.id.code_fragment_bottom));
        bottomSheetBehavior.setDraggable(true);
        bottomSheetBehavior.setHideable(true);
        bottomSheetBehavior.setFitToContents(false);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        //关闭手势滑动
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(View drawerView) {
                InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                inputMethodManager.hideSoftInputFromWindow(drawerView.getWindowToken(), 0);
            }
        });
        undoBtn.setOnClickListener(v -> {
            bodyPartial.undo();
        });
        editBtn.setOnClickListener(v -> {
            editMenuManager.showMenu(bodyPartial.getActiveWindow());
        });
        rightMenuBtn.setOnClickListener(v -> {
            domainMenuManager.showMenu(getFramework().getDataHolder());
        });
        runConfigView.setOnClickListener(view -> {
            chooseRunConfig();
        });
        runButton.setOnClickListener(v -> {
            bodyPartial.saveAllFiles();
            viewModel.runProject();
        });
        runButton.setOnLongClickListener(v -> {
            chooseRunConfig();
            return true;
        });
        findViewById(R.id.top_left_menu).setOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });
        //设置标题图标
        titleIconView.setImageDrawable(projectManager.getTypeDescription().getIcon());
        titleIconView.setOnClickListener(v -> {
        });

        this.domainMenuManager = new DynamicActionMenuManager<>(rightMenuBtn, new DomainMenuLayout(), domainMenuService);
        this.editMenuManager = new DynamicActionMenuManager<>(editBtn, new DomainMenuLayout(), editMenuService);
        bindViewModel();
    }

    private void bindViewModel() {
        withState(viewModel.runConfigName, name -> {
            runConfigView.setTitle(name);
        });
        withState(viewModel.showBanner, bannerWrapper -> {
            if (bannerWrapper == null) {
                bodyPartial.hideBanner();
            } else {
                bodyPartial.showBanner(bannerWrapper.level, bannerWrapper.banner);
            }
        });
        withState(viewModel.isProjectBuilding, isBuilding -> {
            if (isBuilding) {
                runButton.setVisibility(View.GONE);
                runProgressBar.setVisibility(View.VISIBLE);
            } else {
                runButton.setVisibility(View.VISIBLE);
                runProgressBar.setVisibility(View.GONE);
            }
        });
    }

    private void openProject() {
        viewModel.openProject(project, projectManager, loadingState -> {
            if (loadingState == DomainViewModel.LoadingState.BEFORE) {
                runOnUiThread(() -> {
                    leftPartial.beforeLoadingProject(project, projectManager);
                    rightPartial.beforeLoadingProject(project, projectManager);
                });
            } else if (loadingState == DomainViewModel.LoadingState.AFTER) {
                runOnUiThread(() -> {
                    bodyPartial.startWork();
                    leftPartial.afterLoadingProject(project, projectManager);
                    rightPartial.afterLoadingProject(project, projectManager);
                });
                V1BuildLogPage toolPage = findToolPage(V1BuildLogPage.class);
                if (toolPage != null) {
                    toolPage.setLogger(project.getLogger());
                }
            }
        });
    }

    private void chooseRunConfig() {
        project.withComponent(RunManager.class, runManager -> {
            List<RunConfiguration> configs = runManager.getRunConfigurations();
            QiBottomListDialog dialog = QiBottomListDialog.make(this);
            dialog.setTitle(R.string.dialog_title_run_config);
            dialog.setContentItems(configs, RunConfiguration::getName, (adapterView, view, i, l) -> {
                RunConfiguration runConfiguration = configs.get(i);
                runManager.setActiveRunConfiguration(runConfiguration);
                bodyPartial.saveAllFiles();
                viewModel.runProject();
                dialog.dismiss();
            });
        });
    }

    public void saveAll() {
        bodyPartial.saveAllFiles();
    }

    public void startFindMode() {
        bodyPartial.startFindMode();
    }

    public void startReplaceMode() {
        bodyPartial.startReplaceMode();
    }

    @Override
    public void openPlatformLogPage() {
        getFramework().performAction0(DomainActionKeys.OPEN_PLATFORM_LOG_PAGE);
    }

    @Override
    public void openBuildLogPage() {
        getFramework().performAction0(DomainActionKeys.OPEN_BUILD_LOG_PAGE);
    }

    @Override
    public void openStructurePage() {
        openToolPage(ProjectStructurePage.ID_STRUCTURE);
    }

    @Override
    public ToolPage findToolPage(String pageId) {
        ToolPage page = leftPartial.findPage(pageId);
        if (page == null) {
            page = rightPartial.findPage(pageId);
        }
        if (page == null) {
            page = bottomPartial.findPage(pageId);
        }
        if (page instanceof ToolPageFragment) {
            return ((ToolPageFragment) page).getDelegate();
        }
        return page;
    }

    @Override
    public <T extends ToolPage> T findToolPage(Class<T> pageClass) {
        T page = leftPartial.findPage(pageClass);
        if (page == null) {
            page = rightPartial.findPage(pageClass);
        }
        if (page == null) {
            page = bottomPartial.findPage(pageClass);
        }
        return page;
    }

    @Override
    public void openToolPage(String pageId) {
        ToolPage toolPage = findToolPage(pageId);
        if (toolPage == null) {
            return;
        }
        switch (toolPage.getAnchor()) {
            case LEFT:
                drawerLayout.openDrawer(GravityCompat.START);
                leftPartial.showPage(pageId);
                break;
            case RIGHT:
                drawerLayout.openDrawer(GravityCompat.END);
                rightPartial.showPage(pageId);
                break;
            case BOTTOM:
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HALF_EXPANDED);
                bottomPartial.showPage(pageId);
                break;
            case BOTTOM_EXPANDED:
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                bottomPartial.showPage(pageId);
                break;
        }
    }

    @Override
    public void closeAreas() {
        drawerLayout.closeDrawers();
    }

    @Override
    public void closeArea(PageAnchor anchor) {
        drawerLayout.closeDrawer(convertAnchor(anchor));
    }

    @Override
    public boolean isAnyAreaOpen() {
        return drawerLayout.isDrawerOpen(GravityCompat.START) || drawerLayout.isDrawerOpen(GravityCompat.END);
    }

    @Override
    public boolean isAreaOpen(PageAnchor anchor) {
        return drawerLayout.isDrawerOpen(convertAnchor(anchor));
    }

    @Override
    public void mSetTitle(String title) {

    }

    @Override
    public String mGetTitle() {
        return getString(R.string.title_domain);
    }

    @Override
    public void mSetProgressVisibility(boolean visibility) {

    }

    @GravityInt
    private int convertAnchor(PageAnchor anchor) {
        switch (anchor) {
            case LEFT:
                return (GravityCompat.START);
            case RIGHT:
                return (GravityCompat.END);
            default:
                throw new IllegalArgumentException("Unknown anchor");
        }
    }
}