package com.rapid.api.component.page;

import android.app.ActionBar;
import android.app.ActivityManager;
import android.app.VoiceInteractor;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.transition.Scene;
import android.transition.TransitionManager;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toolbar;

public interface ActivityFunction {
    Intent getIntent();

    void setIntent(Intent newIntent);

    WindowManager getWindowManager();

    Window getWindow();

    View getCurrentFocus();

    boolean isVoiceInteraction();

    boolean isVoiceInteractionRoot();

    VoiceInteractor getVoiceInteractor();

    boolean isLocalVoiceInteractionSupported();

    void startLocalVoiceInteraction(Bundle privateOptions);

    void stopLocalVoiceInteraction();

    void requestShowKeyboardShortcuts();

    void dismissKeyboardShortcutsHelper();

    boolean showAssist(Bundle args);

    boolean isInMultiWindowMode();

    <T extends View> T findViewById(int id);

    ActionBar getActionBar();

    void setActionBar(Toolbar toolbar);

    void setContentView(int layoutResID);

    void setContentView(View view);

    void setContentView(View view, ViewGroup.LayoutParams params);

    void addContentView(View view, ViewGroup.LayoutParams params);

    TransitionManager getContentTransitionManager();

    void setContentTransitionManager(TransitionManager tm);

    Scene getContentScene();

    void setFinishOnTouchOutside(boolean finish);

    void openOptionsMenu();

    void closeOptionsMenu();

    void registerForContextMenu(View view);

    void unregisterForContextMenu(View view);

    void openContextMenu(View view);

    void closeContextMenu();

    SearchEvent getSearchEvent();

    void startSearch(String initialQuery, boolean selectInitialQuery,
                     Bundle appSearchData, boolean globalSearch);

    void triggerSearch(String query, Bundle appSearchData);

    boolean requestWindowFeature(int featureId);

    void setFeatureDrawableResource(int featureId, int resId);

    void setFeatureDrawableUri(int featureId, Uri uri);

    void setFeatureDrawable(int featureId, Drawable drawable);

    void setFeatureDrawableAlpha(int featureId, int alpha);

    LayoutInflater getLayoutInflater();

    MenuInflater getMenuInflater();

    void setTheme(int resid);

    void requestPermissions(String[] permissions, int requestCode);

    boolean shouldShowRequestPermissionRationale(String permission);

    void startActivity(Intent intent);

    void startActivity(Intent intent, Bundle options);
    void startActivityForResult(Intent intent, int requestCode);

    void startActivityForResult(Intent intent, int requestCode, Bundle options);

    void overridePendingTransition(int enterAnim, int exitAnim);

    void setResult(int resultCode);

    void setResult(int resultCode, Intent data);

    void setVisible(boolean visible);

    boolean isFinishing();

    boolean isDestroyed();

    void recreate();

    void finish();

    int getTaskId();

    boolean moveTaskToBack(boolean nonRoot);

    void setTitle(CharSequence title);

    void setTitle(int titleId);

    CharSequence getTitle();

    int getTitleColor();

    void setTaskDescription(ActivityManager.TaskDescription taskDescription);

    void runOnUiThread(Runnable action);

    ActionMode startActionMode(ActionMode.Callback callback);

    ActionMode startActionMode(ActionMode.Callback callback, int type);
}
