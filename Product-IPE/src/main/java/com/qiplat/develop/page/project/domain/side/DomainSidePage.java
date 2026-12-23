package com.qiplat.develop.page.project.domain.side;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.qiplat.develop.R;
import com.rapid.android.ui.widget.bar.ToolPageTitleBar;
import com.rapid.android.ui.widget.partial.PartialPage;
import com.rapid.api.component.page.side.SidePage;
import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

import java.util.ArrayList;
import java.util.List;

public abstract class DomainSidePage extends PartialPage implements SidePage, ProjectLifecycleEvent {
    private final static int MAX_PAGE_COUNT = 5;

    protected ToolPageTitleBar titleView;
    protected ViewGroup bottomLayout;
    protected ViewPager2 viewPager;
    protected MyPagerAdapter adapter;
    protected List<ToolPageFragment> toolPages = new ArrayList<>();

    @Override
    public View onCreateView(Context context, ViewGroup container) {
        View view = LayoutInflater.from(context).inflate(getLayoutRes(), container);
        //监听事件
        initOnClick(view);
        return view;
    }

    public void showPage(int index) {
        viewPager.setCurrentItem(index);
    }

    public void showPage(String pageId) {
        for (int i = 0; i < toolPages.size(); i++) {
            ToolPage page = toolPages.get(i);
            if (page.getPageId().equals(pageId)) {
                showPage(i);
            }
        }
    }

    @Override
    public void addPage(ToolPage page) {
        if (toolPages.size() >= MAX_PAGE_COUNT) {
            return;
        }
        addTextView(
                page.getName(),
                getAppTheme().getColor(AppTheme.COLOR_TEXT_PRIMARY),
                toolPages.size()
        );
        toolPages.add(new ToolPageFragment(page));
        adapter.notifyItemInserted(toolPages.size() - 1);
    }

    @Override
    public ToolPage findPage(String pageId) {
        int pageIndex = findPageIndex(pageId);
        if (pageIndex != -1) {
            return toolPages.get(pageIndex);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends ToolPage> T findPage(Class<T> pageClass) {
        for (ToolPageFragment fragment : toolPages) {
            if (fragment.getDelegate().getClass() == pageClass) {
                return (T) fragment.getDelegate();
            }
        }
        return null;
    }

    @Override
    public void removePage(String pageId) {
        int index = findPageIndex(pageId);
        if (index == -1) {
            return;
        }
        toolPages.remove(index);
        adapter.notifyItemRemoved(index);
    }

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {
        for (ToolPageFragment toolPage : toolPages) {
            toolPage.beforeLoadingProject(project, manager);
        }
    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        for (ToolPageFragment toolPage : toolPages) {
            toolPage.afterLoadingProject(project, manager);
        }
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {
        for (ToolPageFragment toolPage : toolPages) {
            toolPage.onCloseProject(project, manager);
        }
    }

    public int findPageIndex(String pageId) {
        for (int i = 0; i < toolPages.size(); i++) {
            ToolPageFragment page = toolPages.get(i);
            if (page.getPageId().equals(pageId)) {
                return i;
            }
        }
        return -1;
    }

    @LayoutRes
    public abstract int getLayoutRes();
    public abstract ToolPageTitleBar getTitleView(View rootView);
    public abstract ViewGroup getBottomContainer(View rootView);
    public abstract ViewPager2 getPageContainer(View rootView);

    @SuppressLint("UseCompatLoadingForDrawables")
    private void addTextView(String text, int color, int index) {
        AppCompatTextView view = new AppCompatTextView(requireActivity());
        view.setText(text);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(14F);
        view.setTextColor(color);
        view.setBackground(requireContext().getDrawable(R.drawable.bac_ripple));
        bottomLayout.addView(view);
        LinearLayoutCompat.LayoutParams params = (LinearLayoutCompat.LayoutParams) view.getLayoutParams();
        params.weight = 1.0F;
        params.width = LinearLayoutCompat.LayoutParams.WRAP_CONTENT;
        params.height = LinearLayoutCompat.LayoutParams.MATCH_PARENT;
        view.setLayoutParams(params);
        view.setOnClickListener(v -> {
            viewPager.setCurrentItem(index);
        });
    }

    private void initOnClick(View view) {
        view.setOnClickListener((v) -> {
            //do nothing
        });
        titleView = getTitleView(view);
        bottomLayout = getBottomContainer(view);
        viewPager = getPageContainer(view);
        adapter = new MyPagerAdapter(requireActivity());
        viewPager.setAdapter(adapter);
        viewPager.setUserInputEnabled(false);
        viewPager.setOffscreenPageLimit(5);
        viewPager.registerOnPageChangeCallback(new MyPageChangeCallBack());

    }

    public class MyPagerAdapter extends FragmentStateAdapter {

        public MyPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return toolPages.get(position);
        }

        @Override
        public int getItemCount() {
            return toolPages.size();
        }
    }

    public class MyPageChangeCallBack extends ViewPager2.OnPageChangeCallback {
        @Override
        public void onPageSelected(int position) {
            super.onPageSelected(position);
            // 更改标题和菜单
            ToolPageFragment fragment = toolPages.get(position);
            titleView.setTitle(fragment.getName());
            titleView.setMenuActions(fragment.getMenus());
            // 更改底部文本颜色
            for (int i = 0; i < bottomLayout.getChildCount(); i++) {
                TextView tv = (TextView) bottomLayout.getChildAt(i);
                if (i == position) {
                    tv.setTextColor(getAppTheme().getColor(AppTheme.COLOR_PRIMARY));
                } else {
                    tv.setTextColor(getAppTheme().getColor(AppTheme.COLOR_TEXT_PRIMARY));
                }
            }
        }
    }
}