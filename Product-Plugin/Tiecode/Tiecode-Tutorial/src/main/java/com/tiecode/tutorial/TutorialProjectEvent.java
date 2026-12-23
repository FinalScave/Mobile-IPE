package com.tiecode.tutorial;

import static androidx.fragment.app.FragmentManager.*;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.builder.AbstractTarget;
import com.rapid.framework.data.Key;
import com.rapid.framework.extension.annotation.Import;
import com.rapid.framework.extension.assembly.DIObserver;
import com.takusemba.spotlight.OnSpotlightEndedListener;
import com.takusemba.spotlight.SimpleTarget;
import com.takusemba.spotlight.Spotlight;
import com.takusemba.spotlight.Target;

/**
 * Created by Scave on 2024/10/23
 */
public class TutorialProjectEvent extends BaseObject implements ProjectLifecycleEvent, DIObserver {
    @Import
    private Activity activity;
    private SpotlightModel[] models;
    private int index = -1;

    @Override
    public void onDIHappened(Key<?> key, Object value) {
        if (key == CommonDataKeys.ACTIVITY) {
            String activityName = activity.getClass().getSimpleName();
            if (activityName.contains("IPEMain")) {
                showMainTutorial();
            }
        }
    }

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {

    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        runUI(() -> {

        });
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {

    }

    private View findView(String id) {
        return findView(activity.getWindow().getDecorView(), id);
    }

    private View findView(View view, String id) {
        int viewId = activity.getResources().getIdentifier(id, "id", activity.getPackageName());
        return view.findViewById(viewId);
    }

    private ViewGroup getDecorView() {
        return (ViewGroup) activity.getWindow().getDecorView();
    }

    void showSpotlights(SpotlightModel[] models) {
        this.models = models;
        this.index = 0;
        showSpotlight(index);
    }

    void showSpotlight(int i) {
        Target target = new SimpleTarget.Builder(activity)
                .setTitle(models[i].title)
                .setDescription(models[i].description)
                .setPoint(models[i].view)
                .setRadius(72)
                .build();
        models[i].view = null;
        Spotlight.with(activity)
                .setTargets(target)
                .setDuration(500L)
                .setOverlayColor(0xCC000000)
                .setOnSpotlightEndedListener(() -> {
                    if (index < models.length - 1) {
                        showSpotlight(++index);
                    }
                })
                .start();
    }

    private void showMainTutorial() {
        AppCompatActivity appCompatActivity = (AppCompatActivity) activity;
        appCompatActivity.getSupportFragmentManager().registerFragmentLifecycleCallbacks(new FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentViewCreated(@NonNull FragmentManager fm, @NonNull Fragment f, @NonNull View v, @Nullable Bundle savedInstanceState) {
                super.onFragmentViewCreated(fm, f, v, savedInstanceState);
                if (f.getClass().getSimpleName().contains("AppBar")) {
                    v.postDelayed(() -> {
                        SpotlightModel menuStart = new SpotlightModel(findView(v, "menu_start"),
                                "创建工程", "点击创建工程或者打开本地工程");
                        SpotlightModel compass = new SpotlightModel(findView(v, "bar_compass"),
                                "显示菜单", "点击显示菜单");
                        SpotlightModel help = new SpotlightModel(findView(v, "bar_help"),
                                "文档教程", "查看文档教程");
                        SpotlightModel plugin = new SpotlightModel(findView(v, "bar_plugin"),
                                "插件管理", "管理已安装插件");
                        SpotlightModel setting = new SpotlightModel(findView(v, "bar_setting"),
                                "进入设置", "进入App设置界面");
                        showSpotlights(new SpotlightModel[]{menuStart, compass, help, plugin, setting});
                    }, 500);
                    appCompatActivity.getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(this);
                }
            }
        }, true);
    }
}
