package com.qiplat.open.ui.widget.tab;

import android.view.View;

public interface OnTabEventListener {
    void onTabClose(int position);

    void onTabSelected(View tabView, int position);

    void onTabLongPress(View tabView, int position);
}