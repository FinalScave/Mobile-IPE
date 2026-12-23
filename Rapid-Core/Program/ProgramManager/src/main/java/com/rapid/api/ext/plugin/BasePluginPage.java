package com.rapid.api.ext.plugin;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.DirectAction;
import android.app.VoiceInteractor;
import android.app.assist.AssistContent;
import android.content.Intent;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.PersistableBundle;
import android.transition.Scene;
import android.transition.TransitionManager;
import android.view.ActionMode;
import android.view.ContextMenu;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toolbar;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.rapid.api.component.page.plugin.PluginPage;
import com.rapid.api.component.page.AnimActionablePage;
import com.rapid.api.ext.PlatformFunction;
import com.rapid.framework.annotation.Internal;

import java.util.List;
import java.util.function.Consumer;

/**
 * 基础插件窗口
 */
public abstract class BasePluginPage extends ContextThemeWrapper implements PluginPage, PlatformFunction {
    private Activity hostActivity;
    private CombinedResources resources;

    @Override
    public final Activity getActivity() {
        return hostActivity;
    }

    @Internal
    public final void attachActivity(Activity hostActivity) {
        this.hostActivity = hostActivity;
        attachBaseContext(hostActivity);
    }

    @Override
    public Resources getResources() {
        if (resources == null) {
            resources = new CombinedResources(hostActivity.getResources(),
                    AndroidPlugins.getContext(this).getResources());
        }
        return resources;
    }

    @Override
    public Resources.Theme getTheme() {
        return hostActivity.getTheme();
    }

    /** @noinspection unchecked*/
    @Override
    public void startActivity(Intent intent) {
        if (hostActivity instanceof AnimActionablePage) {
            ((AnimActionablePage) hostActivity).mStartActivity(intent);
        } else {
            hostActivity.startActivity(intent);
        }
    }

    /** @noinspection unchecked*/
    @Override
    public void startActivityForResult(Intent intent, int requestCode) {
        if (hostActivity instanceof AnimActionablePage) {
            ((AnimActionablePage) hostActivity).mStartActivityForResult(intent, requestCode);
        } else {
            hostActivity.startActivityForResult(intent, requestCode);
        }
    }

    @Override
    public void startActivityForResult(Intent intent, int requestCode, Bundle options) {
        hostActivity.startActivityForResult(intent, requestCode, options);
    }

    @Override
    public void overridePendingTransition(int enterAnim, int exitAnim) {
        hostActivity.overridePendingTransition(enterAnim, exitAnim);
    }

    @Override
    public final void setResult(int resultCode) {
        hostActivity.setResult(resultCode);
    }

    @Override
    public void setResult(int resultCode, Intent data) {
        hostActivity.setResult(resultCode, data);
    }

    @Override
    public void setVisible(boolean visible) {
        hostActivity.setVisible(visible);
    }

    @Override
    public boolean isFinishing() {
        return hostActivity.isFinishing();
    }

    @Override
    public boolean isDestroyed() {
        return hostActivity.isDestroyed();
    }

    @Override
    public void recreate() {
        hostActivity.recreate();
    }

    @Override
    public final void finish() {
        hostActivity.finish();
    }

    @Override
    public int getTaskId() {
        return hostActivity.getTaskId();
    }

    @Override
    public boolean moveTaskToBack(boolean nonRoot) {
        return hostActivity.moveTaskToBack(nonRoot);
    }

    @Override
    public void setTitle(CharSequence title) {
        hostActivity.setTitle(title);
    }

    @Override
    public void setTitle(int titleId) {
        hostActivity.setTitle(titleId);
    }

    @Override
    public CharSequence getTitle() {
        return hostActivity.getTitle();
    }

    @Override
    public int getTitleColor() {
        return hostActivity.getTitleColor();
    }

    @Override
    public void setTaskDescription(ActivityManager.TaskDescription taskDescription) {
        hostActivity.setTaskDescription(taskDescription);
    }

    @Override
    public void runOnUiThread(Runnable action) {
        hostActivity.runOnUiThread(action);
    }

    @Override
    public ActionMode startActionMode(ActionMode.Callback callback) {
        return hostActivity.startActionMode(callback);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public ActionMode startActionMode(ActionMode.Callback callback, int type) {
        return hostActivity.startActionMode(callback, type);
    }

    @Override
    public boolean onBack() {
        return true;
    }

    @Override
    public void onStart() {

    }

    @Override
    public void onRestart() {

    }

    @Override
    public void onPause() {

    }

    @Override
    public void onStop() {

    }

    @Override
    public void onResume() {

    }

    @Override
    public void onPostResume() {

    }

    @Override
    public void onDestroy() {

    }

    @Override
    public void onStateNotSaved() {

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

    }

    @Override
    public void onApplyThemeResource(Resources.Theme theme, int resid, boolean first) {

    }

    @Override
    public void onTopResumedActivityChanged(boolean isTopResumedActivity) {

    }

    @Override
    public void onLocalVoiceInteractionStarted() {

    }

    @Override
    public void onLocalVoiceInteractionStopped() {

    }

    @Override
    public void onNewIntent(Intent intent) {

    }

    @Override
    public void onSaveInstanceState(Bundle outState) {

    }

    @Override
    public void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState) {

    }

    @Override
    public void onUserLeaveHint() {

    }

    @Override
    public void onProvideAssistData(Bundle data) {

    }

    @Override
    public void onProvideAssistContent(AssistContent outContent) {

    }

    @Override
    public void onGetDirectActions(CancellationSignal cancellationSignal, Consumer<List<DirectAction>> callback) {

    }

    @Override
    public void onPerformDirectAction(String actionId, Bundle arguments, CancellationSignal cancellationSignal, Consumer<Bundle> resultListener) {

    }

    @Override
    public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {

    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode, Configuration newConfig) {

    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {

    }

    @Override
    public boolean onPictureInPictureRequested() {
        return true;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {

    }

    @Override
    public Object onRetainNonConfigurationInstance() {
        return null;
    }

    @Override
    public void onLowMemory() {

    }

    @Override
    public void onTrimMemory(int level) {

    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        return true;
    }

    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        return true;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        return true;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return true;
    }

    @Override
    public boolean dispatchTrackballEvent(MotionEvent ev) {
        return true;
    }

    @Override
    public boolean dispatchKeyShortcutEvent(KeyEvent event) {
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return true;
    }

    @Override
    public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        return true;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        return true;
    }

    @Override
    public boolean onKeyMultiple(int keyCode, int repeatCount, KeyEvent event) {
        return true;
    }

    @Override
    public boolean onKeyShortcut(int keyCode, KeyEvent event) {
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return true;
    }

    @Override
    public boolean onTrackballEvent(MotionEvent event) {
        return true;
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        return true;
    }

    @Override
    public void onUserInteraction() {

    }

    @Override
    public void onWindowAttributesChanged(WindowManager.LayoutParams params) {

    }

    @Override
    public void onContentChanged() {

    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {

    }

    @Override
    public void onAttachedToWindow() {

    }

    @Override
    public void onDetachedFromWindow() {

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {

    }

    @Override
    public void onActivityReenter(int resultCode, Intent data) {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        return false;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return false;
    }

    @Override
    public void onOptionsMenuClosed(Menu menu) {

    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {

    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        return false;
    }

    @Override
    public void onContextMenuClosed(Menu menu) {

    }

    @Override
    public Intent getIntent() {
        return hostActivity.getIntent();
    }

    @Override
    public void setIntent(Intent newIntent) {
        hostActivity.setIntent(newIntent);
    }

    @Override
    public WindowManager getWindowManager() {
        return hostActivity.getWindowManager();
    }

    @Override
    public Window getWindow() {
        return hostActivity.getWindow();
    }

    @Override
    public View getCurrentFocus() {
        return hostActivity.getCurrentFocus();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public boolean isVoiceInteraction() {
        return hostActivity.isVoiceInteraction();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public boolean isVoiceInteractionRoot() {
        return hostActivity.isVoiceInteractionRoot();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public VoiceInteractor getVoiceInteractor() {
        return hostActivity.getVoiceInteractor();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public boolean isLocalVoiceInteractionSupported() {
        return hostActivity.isLocalVoiceInteractionSupported();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void startLocalVoiceInteraction(Bundle privateOptions) {
        hostActivity.startLocalVoiceInteraction(privateOptions);
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void stopLocalVoiceInteraction() {
        hostActivity.stopLocalVoiceInteraction();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void requestShowKeyboardShortcuts() {
        hostActivity.requestShowKeyboardShortcuts();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void dismissKeyboardShortcutsHelper() {
        hostActivity.dismissKeyboardShortcutsHelper();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public boolean showAssist(Bundle args) {
        return hostActivity.showAssist(args);
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public boolean isInMultiWindowMode() {
        return hostActivity.isInMultiWindowMode();
    }

    @Override
    public <T extends View> T findViewById(int id) {
        return hostActivity.findViewById(id);
    }

    @Override
    public ActionBar getActionBar() {
        return hostActivity.getActionBar();
    }

    @Override
    public void setActionBar(Toolbar toolbar) {
        hostActivity.setActionBar(toolbar);
    }

    @Override
    public void setContentView(int layoutResID) {
        hostActivity.setContentView(layoutResID);
    }

    @Override
    public void setContentView(View view) {
        hostActivity.setContentView(view);
    }

    @Override
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        setContentView(view, params);
    }

    @Override
    public void addContentView(View view, ViewGroup.LayoutParams params) {
        setContentView(view, params);
    }

    @Override
    public TransitionManager getContentTransitionManager() {
        return hostActivity.getContentTransitionManager();
    }

    @Override
    public void setContentTransitionManager(TransitionManager tm) {
        hostActivity.setContentTransitionManager(tm);
    }

    @Override
    public Scene getContentScene() {
        return hostActivity.getContentScene();
    }

    @Override
    public void setFinishOnTouchOutside(boolean finish) {
        hostActivity.setFinishOnTouchOutside(finish);
    }

    @Override
    public void openOptionsMenu() {
        hostActivity.openOptionsMenu();
    }

    @Override
    public void closeOptionsMenu() {
        hostActivity.closeOptionsMenu();
    }

    @Override
    public void registerForContextMenu(View view) {
        hostActivity.registerForContextMenu(view);
    }

    @Override
    public void unregisterForContextMenu(View view) {
        hostActivity.unregisterForContextMenu(view);
    }

    @Override
    public void openContextMenu(View view) {
        hostActivity.openContextMenu(view);
    }

    @Override
    public void closeContextMenu() {
        hostActivity.closeContextMenu();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public SearchEvent getSearchEvent() {
        return hostActivity.getSearchEvent();
    }

    @Override
    public void startSearch(String initialQuery, boolean selectInitialQuery, Bundle appSearchData, boolean globalSearch) {
        hostActivity.startSearch(initialQuery, selectInitialQuery, appSearchData, globalSearch);
    }

    @Override
    public void triggerSearch(String query, Bundle appSearchData) {
        hostActivity.triggerSearch(query, appSearchData);
    }

    @Override
    public boolean requestWindowFeature(int featureId) {
        return hostActivity.requestWindowFeature(featureId);
    }

    @Override
    public void setFeatureDrawableResource(int featureId, int resId) {
        hostActivity.setFeatureDrawableResource(featureId, resId);
    }

    @Override
    public void setFeatureDrawableUri(int featureId, Uri uri) {
        hostActivity.setFeatureDrawableUri(featureId, uri);
    }

    @Override
    public void setFeatureDrawable(int featureId, Drawable drawable) {
        hostActivity.setFeatureDrawable(featureId, drawable);
    }

    @Override
    public void setFeatureDrawableAlpha(int featureId, int alpha) {
        hostActivity.setFeatureDrawableAlpha(featureId, alpha);
    }

    @Override
    public LayoutInflater getLayoutInflater() {
        return hostActivity.getLayoutInflater();
    }

    @Override
    public MenuInflater getMenuInflater() {
        return hostActivity.getMenuInflater();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void requestPermissions(String[] permissions, int requestCode) {
        hostActivity.requestPermissions(permissions, requestCode);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public boolean shouldShowRequestPermissionRationale(String permission) {
        return hostActivity.shouldShowRequestPermissionRationale(permission);
    }
}
