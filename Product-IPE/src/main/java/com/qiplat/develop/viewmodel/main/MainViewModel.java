package com.qiplat.develop.viewmodel.main;

import androidx.lifecycle.ViewModel;

import com.rapid.android.ui.lifecycle.LiveData;

public class MainViewModel extends ViewModel {
    public LiveData<Boolean> showTopic = new LiveData<>(false);
    public LiveData<Boolean> showHot = new LiveData<>(false);
}
