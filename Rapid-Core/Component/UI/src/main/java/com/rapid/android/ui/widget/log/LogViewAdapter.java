package com.rapid.android.ui.widget.log;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import java.util.List;

public class LogViewAdapter extends PagerAdapter {

    public List<HyperLinkedLogView> views;

    public LogViewAdapter(List<HyperLinkedLogView> views) {
        this.views = views;
    }

    @Override
    public int getCount() {
        return views.size();
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        if (views.contains((View) object)) {
            return views.indexOf((View) object);
        } else {
            return POSITION_NONE;
        }
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        ((ViewPager)container).removeView((View) object);
    }

    @NonNull
    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        HyperLinkedLogView view = views.get(position);
        container.addView(view, 0, new ViewGroup.LayoutParams(-1, -1));
        return view;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }
}
