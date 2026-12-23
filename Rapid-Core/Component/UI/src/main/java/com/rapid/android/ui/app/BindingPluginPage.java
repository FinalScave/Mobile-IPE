package com.rapid.android.ui.app;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LifecycleRegistry;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewbinding.ViewBinding;

import com.rapid.android.ui.lifecycle.AbsLiveData;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;

public abstract class BindingPluginPage<VB extends ViewBinding> extends RapidPluginPage implements LifecycleOwner {
    protected LifecycleRegistry lifecycleRegistry = new LifecycleRegistry(this);
    protected VB binding;
    protected ViewModelProvider viewModelProvider;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE);
        this.binding = getBinding();
        initialize(binding.getRoot(), getPageTitle());
    }

    @Override
    public void onStart() {
        super.onStart();
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START);
    }

    @Override
    public void onResume() {
        super.onResume();
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME);
    }

    @Override
    public void onPause() {
        super.onPause();
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY);
    }

    protected abstract String getPageTitle();

    public <VM extends ViewModel> VM getViewModel(Class<VM> vmClass) {
        return viewModelProvider.get(vmClass);
    }

    protected <T> void withState(AbsLiveData<T> liveData, Observer<T> observer) {
        liveData.observe(this, observer);
    }

    @SuppressWarnings("unchecked")
    private VB getBinding() {
        ParameterizedType type = (ParameterizedType) this.getClass().getGenericSuperclass();
        Class<VB> viewBindingType = (Class<VB>) type.getActualTypeArguments()[0];
        try {
            Method inflateMethod = viewBindingType.getDeclaredMethod("inflate", LayoutInflater.class);
            return (VB) inflateMethod.invoke(null, getLayoutInflater());
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @NonNull
    @Override
    public Lifecycle getLifecycle() {
        return lifecycleRegistry;
    }
}
