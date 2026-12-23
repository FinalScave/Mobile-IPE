package com.qiplat.develop.page.module.program;


import android.annotation.SuppressLint;
import android.app.DirectAction;
import android.app.assist.AssistContent;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.PersistableBundle;
import android.view.ContextMenu;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.android.ui.app.PluginFormHost;
import com.rapid.android.ui.app.RapidBackActivity;
import com.rapid.api.component.page.plugin.PluginPage;
import com.rapid.api.ext.app.PageNames;
import com.rapid.api.ext.plugin.AndroidPlugins;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.framework.extension.SafeCommand;

import java.util.List;
import java.util.Stack;
import java.util.function.Consumer;

/**
 * 书契风格的插件窗口页面
 * @author Scave
 * @since 1.0
 */
public class RapidPluginActivity extends RapidBackActivity implements PluginFormHost {

    protected final static Stack<RapidPluginActivity> ACTIVITIES = new Stack<>();
    protected final static Stack<PluginPage> PAGES = new Stack<>();
    protected PluginPage currentPage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadPluginPage();

        synchronized (RapidPluginActivity.class) {
            ACTIVITIES.push(this);
            if (PAGES.isEmpty()) {
                throw new IllegalStateException("No accessible form can be in use");
            } else {
                currentPage = PAGES.pop();
            }
        }
        SafeCommand.exec(currentPage, form -> {
            form.attachActivity(this);
            form.onCreate(savedInstanceState);
        });
    }

    @Override
    public void setTitle(String title) {
        mSetTitle(title);
    }

    @Override
    protected void initViews() {

    }

    @Override
    protected void onStart() {
        super.onStart();
        currentPage.onStart();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        currentPage.onRestart();
    }

    @Override
    protected void onPause() {
        super.onPause();
        currentPage.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        currentPage.onStop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentPage.onResume();
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        currentPage.onPostResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        currentPage.onDestroy();
        currentPage = null;
        ACTIVITIES.pop();
    }

    @Override
    public void onBackPressed() {
        if (currentPage.onBack()) {
            super.onBackPressed();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        currentPage.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onTopResumedActivityChanged(boolean isTopResumedActivity) {
        super.onTopResumedActivityChanged(isTopResumedActivity);
        currentPage.onTopResumedActivityChanged(isTopResumedActivity);
    }

    @Override
    public void onLocalVoiceInteractionStarted() {
        super.onLocalVoiceInteractionStarted();
        currentPage.onLocalVoiceInteractionStarted();
    }

    @Override
    public void onLocalVoiceInteractionStopped() {
        super.onLocalVoiceInteractionStopped();
        currentPage.onLocalVoiceInteractionStopped();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        currentPage.onNewIntent(intent);
    }

    @Override
    public void onStateNotSaved() {
        super.onStateNotSaved();
        currentPage.onStateNotSaved();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        currentPage.onSaveInstanceState(outState);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState, @NonNull PersistableBundle outPersistentState) {
        super.onSaveInstanceState(outState, outPersistentState);
        currentPage.onSaveInstanceState(outState, outPersistentState);
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        currentPage.onUserLeaveHint();
    }

    @Override
    public void onProvideAssistData(Bundle data) {
        super.onProvideAssistData(data);
        currentPage.onProvideAssistData(data);
    }

    @Override
    public void onProvideAssistContent(AssistContent outContent) {
        super.onProvideAssistContent(outContent);
        currentPage.onProvideAssistContent(outContent);
    }

    @Override
    public void onGetDirectActions(@NonNull CancellationSignal cancellationSignal, @NonNull Consumer<List<DirectAction>> callback) {
        super.onGetDirectActions(cancellationSignal, callback);
        currentPage.onGetDirectActions(cancellationSignal, callback);
    }

    @Override
    public void onPerformDirectAction(@NonNull String actionId, @NonNull Bundle arguments, @NonNull CancellationSignal cancellationSignal, @NonNull Consumer<Bundle> resultListener) {
        super.onPerformDirectAction(actionId, arguments, cancellationSignal, resultListener);
        currentPage.onPerformDirectAction(actionId, arguments, cancellationSignal, resultListener);
    }

    @Override
    public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId);
        currentPage.onProvideKeyboardShortcuts(data, menu, deviceId);
    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode, Configuration newConfig) {
        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig);
        currentPage.onMultiWindowModeChanged(isInMultiWindowMode, newConfig);
    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {
        super.onMultiWindowModeChanged(isInMultiWindowMode);
        currentPage.onMultiWindowModeChanged(isInMultiWindowMode);
    }

    @Override
    public boolean onPictureInPictureRequested() {
        super.onPictureInPictureRequested();
        return currentPage.onPictureInPictureRequested();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        currentPage.onConfigurationChanged(newConfig);
    }

    @Nullable
    @Override
    public Object onRetainCustomNonConfigurationInstance() {
        super.onRetainCustomNonConfigurationInstance();
        return currentPage.onRetainNonConfigurationInstance();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        currentPage.onLowMemory();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        currentPage.onTrimMemory(level);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        super.dispatchGenericMotionEvent(ev);
        return currentPage.dispatchGenericMotionEvent(ev);
    }

    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        super.dispatchPopulateAccessibilityEvent(event);
        return currentPage.dispatchPopulateAccessibilityEvent(event);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        super.dispatchTouchEvent(ev);
        return currentPage.dispatchTouchEvent(ev);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        super.dispatchKeyEvent(event);
        return currentPage.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchTrackballEvent(MotionEvent ev) {
        super.dispatchTrackballEvent(ev);
        return currentPage.dispatchTrackballEvent(ev);
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean dispatchKeyShortcutEvent(KeyEvent event) {
        super.dispatchKeyShortcutEvent(event);
        return currentPage.dispatchKeyShortcutEvent(event);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        super.onKeyDown(keyCode, event);
        return currentPage.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        super.onKeyLongPress(keyCode, event);
        return currentPage.onKeyLongPress(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        super.onKeyUp(keyCode, event);
        return currentPage.onKeyUp(keyCode, event);
    }

    @Override
    public boolean onKeyMultiple(int keyCode, int repeatCount, KeyEvent event) {
        super.onKeyMultiple(keyCode, repeatCount, event);
        return currentPage.onKeyMultiple(keyCode, repeatCount, event);
    }

    @Override
    public boolean onKeyShortcut(int keyCode, KeyEvent event) {
        super.onKeyShortcut(keyCode, event);
        return currentPage.onKeyShortcut(keyCode, event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        super.onTouchEvent(event);
        return currentPage.onTouchEvent(event);
    }

    @Override
    public boolean onTrackballEvent(MotionEvent event) {
        super.onTrackballEvent(event);
        return currentPage.onTrackballEvent(event);
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        super.onGenericMotionEvent(event);
        return currentPage.onGenericMotionEvent(event);
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        currentPage.onUserInteraction();
    }

    @Override
    public void onWindowAttributesChanged(WindowManager.LayoutParams params) {
        super.onWindowAttributesChanged(params);
        if (currentPage != null) {
            currentPage.onWindowAttributesChanged(params);
        }
    }

    @Override
    public void onContentChanged() {
        super.onContentChanged();
        currentPage.onContentChanged();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        currentPage.onWindowFocusChanged(hasFocus);
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        currentPage.onAttachedToWindow();
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (currentPage != null) {
            currentPage.onDetachedFromWindow();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        currentPage.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public void onActivityReenter(int resultCode, Intent data) {
        super.onActivityReenter(resultCode, data);
        currentPage.onActivityReenter(resultCode, data);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        return currentPage.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        return currentPage.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        super.onOptionsItemSelected(item);
        return currentPage.onOptionsItemSelected(item);
    }

    @Override
    public void onOptionsMenuClosed(Menu menu) {
        super.onOptionsMenuClosed(menu);
        currentPage.onOptionsMenuClosed(menu);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        currentPage.onCreateContextMenu(menu, v, menuInfo);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        super.onContextItemSelected(item);
        return currentPage.onContextItemSelected(item);
    }

    @Override
    public void onContextMenuClosed(@NonNull Menu menu) {
        super.onContextMenuClosed(menu);
        currentPage.onContextMenuClosed(menu);
    }

    public static synchronized RapidPluginActivity getTopInstance() {
        return ACTIVITIES.peek();
    }

    private void loadPluginPage() {
        Intent intent = getIntent();
        String pageClassName = intent.getStringExtra(IntentKeys.PLUGIN_PAGE_CLASS);
        if (pageClassName == null) {
            return;
        }
        ClassLoader pageClassLoader = RapidPluginActivity.class.getClassLoader();
        String pluginId = intent.getStringExtra(IntentKeys.PLUGIN_ID);
        if (pluginId != null) {
            ClassLoader pluginLoader = AndroidPlugins.getPluginLoader(pluginId);
            if (pluginLoader != null) {
                pageClassLoader = pluginLoader;
            }
        }
        try {
            Class<?> pageClass = pageClassLoader.loadClass(pageClassName);
            PluginPage page = (PluginPage) pageClass.newInstance();
            PAGES.push(page);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
