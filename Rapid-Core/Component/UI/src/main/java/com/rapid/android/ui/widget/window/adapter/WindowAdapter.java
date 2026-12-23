package com.rapid.android.ui.widget.window.adapter;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.rapid.api.component.widget.window.Window;

import java.util.ArrayList;
import java.util.List;

public class WindowAdapter extends PagerAdapter {

    public List<Window> views;

    public WindowAdapter() {
        this.views = new ArrayList<>(0);
    }

    public WindowAdapter(List<Window> views) {
        this.views = views;
    }

    @Override
    public int getCount() {
        return views.size();
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        if (views.contains((Window) object)) {
            return views.indexOf((Window) object);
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
        Window editor = views.get(position);
        container.addView(editor.getView(), 0);
        return editor;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

}
