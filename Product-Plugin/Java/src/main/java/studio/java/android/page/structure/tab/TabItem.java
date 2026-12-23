package studio.java.android.page.structure.tab;

import android.content.Context;
import android.view.View;

import com.google.android.material.tabs.TabLayout;
import studio.java.android.project.AndroidProject;

public abstract class TabItem {
    private AndroidProject project;

    public TabItem(AndroidProject project) {
        this.project = project;
    }

    public AndroidProject getProject() {
        return project;
    }

    public TabLayout.Tab toTab(TabLayout layout) {
        return layout.newTab().setText(getText()).setId(getId());
    }

    //获取需要展示在TabLayout的View
    public abstract View getDisplayView(Context context);

    public abstract int getId();

    public abstract String getText();

    public abstract void reloadData();
}
