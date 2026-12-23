package com.qiplat.develop.viewmodel.project;

import androidx.lifecycle.ViewModel;

import com.rapid.android.ui.lifecycle.LiveList;
import com.rapid.api.project.preview.ProjectPreview;

import java.util.ArrayList;

public class ProjectListViewModel extends ViewModel {
    public LiveList<ProjectPreview> projectPreviews = new LiveList<>(new ArrayList<>());


}
