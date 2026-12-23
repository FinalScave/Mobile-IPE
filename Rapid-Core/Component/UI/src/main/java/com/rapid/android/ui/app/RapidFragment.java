package com.rapid.android.ui.app;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.rapid.android.ui.lifecycle.AbsLiveData;
import com.rapid.api.component.page.ActionablePage;
import com.rapid.api.ext.PlatformFunction;
import com.rapid.api.framework.common.theme.AppTheme;

/**
 * Fragment基础类
 * @author Scave
 */
public abstract class RapidFragment extends Fragment implements ActionablePage, PlatformFunction {
    protected ViewModelProvider viewModelProvider;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (getActivity() instanceof RapidActivity) {
            viewModelProvider = ((RapidActivity) getActivity()).viewModelProvider;
        } else if (getActivity() instanceof RapidBackActivity) {
            viewModelProvider = ((RapidBackActivity) getActivity()).viewModelProvider;
        } else {
            throw new IllegalStateException("RapidFragment only can be used in RapidActivity/RapidActivity");
        }
    }

    public  <VM extends ViewModel> VM getViewModel(Class<VM> vmClass) {
        return viewModelProvider.get(vmClass);
    }

    protected <T> void withState(AbsLiveData<T> liveData, Observer<T> observer) {
        liveData.observe(this, observer);
    }

    protected AppTheme getAppTheme() {
        return getAppThemeService().getTheme();
    }
}
