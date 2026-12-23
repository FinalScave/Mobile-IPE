package com.qiplat.develop.page.project.domain.side;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.viewpager2.widget.ViewPager2;

import com.qiplat.develop.R;
import com.rapid.android.ui.widget.bar.ToolPageTitleBar;
import com.qiplat.develop.page.project.domain.side.DomainSidePage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.SidePage;

public class RightPartial extends DomainSidePage implements SidePage {
    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.RIGHT;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.fragment_domain_right;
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