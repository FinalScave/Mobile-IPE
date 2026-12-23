package com.qiplat.develop.framework.domain.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class ToolPageViewModel extends ViewModel {
    public MutableLiveData<Boolean> fileOperationLoading = new MutableLiveData<>(false);
    public MutableLiveData<String> fileOperationMessage = new MutableLiveData<>(null);
}
