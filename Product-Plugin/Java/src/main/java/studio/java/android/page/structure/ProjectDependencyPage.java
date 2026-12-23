package studio.java.android.page.structure;

import static com.qiplat.open.ui.util.DensityUtils.dipToPx;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.tabs.TabLayout;
import com.qiplat.open.ui.module.layout.tab.QiTabLayout;
import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.rapid.api.component.page.side.BaseToolPage;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.util.android.layout.Layout;
import com.rapid.api.component.page.side.PageAnchor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import studio.java.android.page.structure.tab.DependencyTab;
import studio.java.android.page.structure.tab.TabItem;
import studio.java.android.project.AndroidProject;

public class ProjectDependencyPage extends BaseToolPage implements ProjectLifecycleEvent {
    public final static String ID = "ID_DEPS";
    private AndroidProject project;
    private QiTabLayout tabLayout;
    private QiLinearLayout contentLayout;
    private boolean viewCreated = false; //界面是否加载完成

    private List<TabItem> tabItems = new ArrayList<>(5);
    private HashMap<Integer, View> tabViews = new HashMap<>();

    @Override
    public String getPageId() {
        return ID;
    }

    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.LEFT;
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        return null;
    }

    @Override
    public String getName() {
        return "结构";
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        // 根布局
        QiLinearLayout root = new QiLinearLayout(context);
        root.setOrientation(QiLinearLayout.VERTICAL);
        root.setPadding(0, dipToPx(context, 3), 0, dipToPx(context, 3));
        // tab
        this.tabLayout = new QiTabLayout(context);
        root.addView(tabLayout);
        Layout.on(tabLayout).widthPx(-1).height(20).marginLeft(10).marginRight(10).apply();
        tabLayout.setTabMode(QiTabLayout.MODE_AUTO);
        // content
        this.contentLayout = new QiLinearLayout(context);
        root.addView(contentLayout);
        Layout.on(contentLayout).widthPx(-1).heightPx(-1).apply();
        initViewEvent();
        return root;
    }

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {

    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        this.project = (AndroidProject) getProjectFramework().getActiveProject();
        tabItems.clear();
        tabItems.add(new DependencyTab(this.project));
        reloadData();
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {

    }

    private void initViewEvent() {
        tabLayout.removeAllTabs();
        for (TabItem item : tabItems) {
            tabLayout.addTab(item.toTab(tabLayout).setText(item.getText()).setId(item.getId()));
            //初始化Tab对应要显示的view
            tabViews.put(item.getId(), item.getDisplayView(getContext()));
            View v = tabViews.get(item.getId());
            v.setVisibility(View.GONE);
            contentLayout.addView(v);
        }
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                for (View v : tabViews.values()) {
                    v.setVisibility(View.GONE);
                }
                tabViews.get(tab.getId()).setVisibility(View.VISIBLE);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        //默认选择第一个
        tabLayout.selectTab(tabLayout.getTabAt(0));
        tabViews.get(tabItems.get(0).getId()).setVisibility(View.VISIBLE);
    }

    public void reloadData() {
        if (!viewCreated) {
            return;
        }
        for (TabItem tabItem : tabItems) {
            tabItem.reloadData();
        }
    }
}
