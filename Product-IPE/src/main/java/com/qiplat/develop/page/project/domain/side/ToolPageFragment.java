package com.qiplat.develop.page.project.domain.side;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.android.ui.app.RapidFragment;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

public final class ToolPageFragment extends RapidFragment implements ToolPage, ProjectLifecycleEvent {
    private final ToolPage delegate;

    public ToolPageFragment() {
        delegate = null;
    }

    public ToolPageFragment(ToolPage delegate) {
        this.delegate = delegate;
    }

    public ToolPage getDelegate() {
        return delegate;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return createView(inflater.getContext(), container);
    }

    @Override
    public String getName() {
        if (delegate == null) {
            return "";
        }
        return delegate.getName();
    }

    @Override
    public String getPageId() {
        if (delegate == null) {
            return "";
        }
        return delegate.getPageId();
    }

    @Override
    public void attachContext(Context context) {
        // do nothing
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        if (delegate == null) {
            return null;
        }
        return delegate.createView(context, container);
    }

    @Override
    public PageAnchor getAnchor() {
        if (delegate == null) {
            return PageAnchor.LEFT;
        }
        return delegate.getAnchor();
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        if (delegate == null) {
            return null;
        }
        return delegate.getMenus();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (delegate != null) {
            delegate.onPause();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (delegate != null) {
            delegate.onStop();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (delegate != null) {
            delegate.onResume();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (delegate != null) {
            delegate.onDestroy();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (delegate != null) {
            delegate.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {
        if (delegate instanceof ProjectLifecycleEvent) {
            ((ProjectLifecycleEvent) delegate).beforeLoadingProject(project, manager);
        }
    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        if (delegate instanceof ProjectLifecycleEvent) {
            ((ProjectLifecycleEvent) delegate).afterLoadingProject(project, manager);
        }
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {
        if (delegate instanceof ProjectLifecycleEvent) {
            ((ProjectLifecycleEvent) delegate).onCloseProject(project, manager);
        }
    }
}
