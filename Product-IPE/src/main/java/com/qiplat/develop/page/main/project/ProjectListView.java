package com.qiplat.develop.page.main.project;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.qiplat.develop.R;
import com.qiplat.develop.page.main.project.adapter.ProjectAdapter;
import com.qiplat.open.ui.module.list.QiEmptyRecyclerView;
import com.rapid.api.project.preview.ProjectPreview;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProjectListView extends QiEmptyRecyclerView {
    private final static Comparator<ProjectPreview> COMPARATOR = new Comparator<ProjectPreview>() {
        @Override
        public int compare(ProjectPreview o1, ProjectPreview o2) {
            return -Long.compare(o1.lastModified(), o2.lastModified());
        }
    };

    private int columnCount = 2;
    private List<ProjectPreview> projectPreviews;
    private ProjectAdapter projectAdapter;

    public ProjectListView(Context context) {
        this(context, null);
    }

    public ProjectListView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ProjectListView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    private void initView() {
        projectAdapter = new ProjectAdapter(R.layout.item_main_project, projectPreviews);
        projectAdapter.setAnimationEnable(false);
        projectAdapter.setAnimationWithDefault(BaseQuickAdapter.AnimationType.ScaleIn);
        setLayoutManagerByColumnCount();
        setAdapter(projectAdapter);
    }

    public void setColumnCount(int columnCount) {
        this.columnCount = columnCount;
        setLayoutManagerByColumnCount();
    }

    public void setProjectPreviews(List<ProjectPreview> projectPreviews) {
        this.projectPreviews = projectPreviews;
        if (projectPreviews != null) {
            Collections.sort(projectPreviews, COMPARATOR);
        }
        projectAdapter.setList(projectPreviews);
        refreshEmptyView();
    }

    public void setOnItemClickListener(ProjectAdapter.OnItemClickListener listener) {
        projectAdapter.setOnItemClickListener(listener);
    }

    public void setOnItemLongClickListener(ProjectAdapter.OnItemLongClickListener listener) {
        projectAdapter.setOnItemLongClickListener(listener);
    }

    public void addProject(ProjectPreview project) {
        projectAdapter.addData(project);
        refreshEmptyView();
    }

    public void addProject(int index, ProjectPreview project) {
        projectAdapter.addData(index, project);
        refreshEmptyView();
    }

    public void removeProject(ProjectPreview project) {
        projectAdapter.remove(project);
        refreshEmptyView();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void forceRefresh() {
        if(projectPreviews == null){
            return;
        }
        List<ProjectPreview> newList = new ArrayList<>(projectPreviews);
        Collections.sort(newList, COMPARATOR);
        projectAdapter.setNewInstance(newList);
        this.projectPreviews = newList;
        refreshEmptyView();
    }

    private void setLayoutManagerByColumnCount() {
        if (columnCount <= 1) {
            setLayoutManager(new LinearLayoutManager(getContext()));
        } else {
            setLayoutManager(new GridLayoutManager(getContext(), columnCount));
        }
    }
}
