package com.rapid.android.ui.app;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewbinding.ViewBinding;

import com.rapid.android.ui.lifecycle.AbsLiveData;
import com.rapid.framework.extension.assembly.Assembly;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;

public abstract class BindingBackActivity<VB extends ViewBinding> extends RapidBackActivity {
    protected VB binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.binding = getBinding();
        initialize(binding.getRoot(), getPageTitle());
    }

    protected abstract String getPageTitle();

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
}
