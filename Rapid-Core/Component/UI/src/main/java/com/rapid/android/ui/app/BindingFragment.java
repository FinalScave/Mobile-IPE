package com.rapid.android.ui.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewbinding.ViewBinding;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;

public abstract class BindingFragment<VB extends ViewBinding> extends RapidFragment {
    protected VB binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.binding = getBinding(inflater, container);
        return binding.getRoot();
    }

    private VB getBinding(LayoutInflater inflater, ViewGroup parent) {
        ParameterizedType type = (ParameterizedType) this.getClass().getGenericSuperclass();
        Class<VB> viewBindingType = (Class<VB>) type.getActualTypeArguments()[0];
        try {
            Method inflateMethod = viewBindingType.getDeclaredMethod("inflate", LayoutInflater.class, ViewGroup.class, boolean.class);
            return (VB) inflateMethod.invoke(null, inflater, parent, false);
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
