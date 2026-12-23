package com.tiecode.tutorial;

import android.view.View;

/**
 * 高光点显示模型
 */
public class SpotlightModel {
    View view;
    String title;
    String description;

    public SpotlightModel(View view, String title, String description) {
        this.view = view;
        this.title = title;
        this.description = description;
    }
}
