package com.rapid.android.ui.widget.log;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.tabs.TabLayout;
import com.qiplat.open.ui.module.viewpager.QiViewPager;
import com.qiplat.open.ui.util.DensityUtils;
import com.rapid.android.ui.R;
import com.rapid.api.component.widget.log.LogView;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.util.Pair;
import com.rapid.util.android.ContextUtils;

import java.util.ArrayList;
import java.util.List;

public class LogGroupView extends LinearLayout {

    private Context context;
    private TabLayout tabLayout;
    private QiViewPager viewPager;
    private LogViewAdapter adapter;
    private List<HyperLinkedLogView> logViews = new ArrayList<>();
    private List<Pair<String, HyperLinkedLogView>> categoryLogViewPairs = new ArrayList<>();
    private LogView.OnHyperLinkClickListener listener;

    public LogGroupView(@NonNull Context context) {
        this(context, null);
    }

    public LogGroupView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LogGroupView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void sendLog(String category, LogMessage message) {
        HyperLinkedLogView logView = checkoutLogView(category);
        logView.sendLog(message);
    }

    public void sendLog(String category, Diagnostic diagnostic) {
        HyperLinkedLogView logView = checkoutLogView(category);
        logView.sendLog(diagnostic);
    }

    public void sendLog(String category, Throwable throwable) {
        HyperLinkedLogView logView = checkoutLogView(category);
        logView.sendLog(throwable);
    }

    public void setOnHyperLinkClickListener(com.rapid.api.component.widget.log.LogView.OnHyperLinkClickListener listener) {
        this.listener = listener;
        for (HyperLinkedLogView logView : logViews) {
            logView.setOnHyperLinkClickListener(listener);
        }
    }

    public void clear(String category) {
        HyperLinkedLogView logView = findLogViewByCategory(category);
        if (logView != null) {
            logView.clear();
        }
    }

    public void clearAll() {
        for (HyperLinkedLogView logView : logViews) {
            logView.clear();
        }
    }

    private void initView(Context context) {
        this.context = context;
        setOrientation(VERTICAL);
        this.tabLayout = new TabLayout(context);
        this.viewPager = new QiViewPager(context);
        int dp40 = DensityUtils.dipToPx(context, 40);

        LayoutParams tabViewParams = new LayoutParams(LayoutParams.MATCH_PARENT, dp40);
        addView(tabLayout, tabViewParams);
        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
        tabLayout.setBackgroundColor(ContextUtils.getColor(context, R.color.windowBackground));

        LayoutParams pagerParams = new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, 1);
        addView(viewPager, pagerParams);
        viewPager.setAdapter(adapter = new LogViewAdapter(logViews));
        viewPager.setScrollEnabled(false);
        tabLayout.addOnTabSelectedListener(new TabLayout.ViewPagerOnTabSelectedListener(viewPager));
    }

    @NonNull
    private HyperLinkedLogView checkoutLogView(String category) {
        for (int i = 0; i < categoryLogViewPairs.size(); i++) {
            Pair<String, HyperLinkedLogView> pair = categoryLogViewPairs.get(i);
            if (category.equals(pair.key)) {
                TabLayout.Tab tab = tabLayout.getTabAt(i);
                tabLayout.selectTab(tab);
                return pair.value;
            }
        }
        return addLogViewAndCheckout(category);
    }

    private HyperLinkedLogView addLogViewAndCheckout(String category) {
        TabLayout.Tab tab = tabLayout.newTab();
        tab.setText(category);
        tabLayout.addTab(tab);
        HyperLinkedLogView logView = new HyperLinkedLogView(context);
        if (listener != null) {
            logView.setOnHyperLinkClickListener(listener);
        }
        logViews.add(logView);
        adapter.notifyDataSetChanged();
        tabLayout.selectTab(tabLayout.getTabAt(tabLayout.getTabCount() - 1));
        categoryLogViewPairs.add(new Pair<>(category, logView));
        return logView;
    }

    private HyperLinkedLogView findLogViewByCategory(String category) {
        for (int i = 0; i < categoryLogViewPairs.size(); i++) {
            Pair<String, HyperLinkedLogView> pair = categoryLogViewPairs.get(i);
            if (category.equals(pair.key)) {
                return pair.value;
            }
        }
        return null;
    }
}
