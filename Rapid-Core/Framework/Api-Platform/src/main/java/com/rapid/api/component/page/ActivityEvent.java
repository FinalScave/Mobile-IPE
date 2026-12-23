package com.rapid.api.component.page;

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

import java.util.List;
import java.util.function.Consumer;

/**
 * Activity事件接口
 *
 * @author Scave
 */
public interface ActivityEvent {
    /**
     * 通知窗口创建
     */
    void onCreate(Bundle savedInstanceState);

    /**
     * 开始载入
     */
    void onStart();

    /**
     * 被重新启动
     */
    void onRestart();

    /**
     * 暂停活动
     */
    void onPause();

    /**
     * 停止活动
     */
    void onStop();

    /**
     * 恢复活动
     */
    void onResume();

    void onPostResume();

    /**
     * 销毁活动
     */
    void onDestroy();

    /**
     * 窗口回调
     *
     * @param requestCode 请求码
     * @param resultCode  结果码
     * @param data        数据信息
     */
    void onActivityResult(int requestCode, int resultCode, Intent data);

    void onTopResumedActivityChanged(boolean isTopResumedActivity);

    void onLocalVoiceInteractionStarted();

    void onLocalVoiceInteractionStopped();

    void onNewIntent(Intent intent);

    void onStateNotSaved();

    void onSaveInstanceState(Bundle outState);

    void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState);

    void onUserLeaveHint();

    void onProvideAssistData(Bundle data);

    void onProvideAssistContent(AssistContent outContent);

    void onGetDirectActions(CancellationSignal cancellationSignal, Consumer<List<DirectAction>> callback);

    void onPerformDirectAction(String actionId, Bundle arguments, CancellationSignal cancellationSignal, Consumer<Bundle> resultListener);


    void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId);

    void onMultiWindowModeChanged(boolean isInMultiWindowMode, Configuration newConfig);

    void onMultiWindowModeChanged(boolean isInMultiWindowMode);

    boolean onPictureInPictureRequested();

    void onConfigurationChanged(Configuration newConfig);

    Object onRetainNonConfigurationInstance();

    void onLowMemory();

    void onTrimMemory(int level);

    boolean dispatchGenericMotionEvent(MotionEvent ev);

    boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event);

    boolean dispatchTouchEvent(MotionEvent ev);

    boolean dispatchKeyEvent(KeyEvent event);

    boolean dispatchTrackballEvent(MotionEvent ev);

    boolean dispatchKeyShortcutEvent(KeyEvent event);

    boolean onKeyDown(int keyCode, KeyEvent event);

    boolean onKeyLongPress(int keyCode, KeyEvent event);

    boolean onKeyUp(int keyCode, KeyEvent event);

    boolean onKeyMultiple(int keyCode, int repeatCount, KeyEvent event);

    boolean onKeyShortcut(int keyCode, KeyEvent event);

    boolean onTouchEvent(MotionEvent event);

    boolean onTrackballEvent(MotionEvent event);

    boolean onGenericMotionEvent(MotionEvent event);

    void onUserInteraction();

    void onWindowAttributesChanged(WindowManager.LayoutParams params);

    void onContentChanged();

    void onWindowFocusChanged(boolean hasFocus);

    void onAttachedToWindow();

    void onDetachedFromWindow();

    void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults);

    void onActivityReenter(int resultCode, Intent data);
    
    boolean onCreateOptionsMenu(Menu menu);

    boolean onPrepareOptionsMenu(Menu menu);

    boolean onOptionsItemSelected(MenuItem item);

    void onOptionsMenuClosed(Menu menu);

    void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo);

    boolean onContextItemSelected(MenuItem item);

    void onContextMenuClosed(Menu menu);
}
