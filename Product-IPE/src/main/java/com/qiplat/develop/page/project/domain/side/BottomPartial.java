package com.qiplat.develop.page.project.domain.side;

import android.view.View;
import android.view.ViewGroup;

import androidx.viewpager2.widget.ViewPager2;

import com.qiplat.develop.R;
import com.rapid.android.ui.widget.bar.ToolPageTitleBar;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.SidePage;

public class BottomPartial extends DomainSidePage implements SidePage {
    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.BOTTOM;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.fragment_domain_bottom;
    }

    @Override
    public ToolPageTitleBar getTitleView(View rootView) {
        return rootView.findViewById(R.id.domain_side_title);
    }

    @Override
    public ViewGroup getBottomContainer(View rootView) {
        return rootView.findViewById(R.id.domain_side_bottom);
    }

    @Override
    public ViewPager2 getPageContainer(View rootView) {
        return rootView.findViewById(R.id.domain_side_viewpager);
    }
}