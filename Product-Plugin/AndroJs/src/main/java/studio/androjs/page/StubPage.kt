package studio.androjs.page

import android.app.ActivityManager
import android.content.Intent
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.ActionMode
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import com.rapid.android.ui.app.RapidPluginPage
import com.rapid.api.component.page.ActivityResultCallback
import com.rapid.api.component.page.plugin.PluginPage
import com.rapid.api.component.widget.selector.FileSelector
import com.rapid.framework.data.Key

class StubPage : RapidPluginPage() {
    override fun onCreate(savedInstanceState: Bundle?) {
    }

    override fun setTheme(resid: Int) {
    }

    override fun setTheme(theme: Resources.Theme?) {
    }

    override fun openConsole(command: String?) {
    }

    override fun openFileSelector(
        suffixes: Array<out String>?,
        callback: FileSelector.FileCallback?
    ) {
    }

    override fun openFileSelector(
        suffixes: Array<out String>?,
        mode: Int,
        callback: FileSelector.FileCallback?
    ) {
    }

    override fun openBrowser(url: String?) {
    }

    override fun startActivityForResult(
        intent: Intent?,
        requestCode: Int,
        callback: ActivityResultCallback?
    ) {
    }

    override fun openSettingsPage(id: String?) {

    }

    override fun startPluginPage(pageClass: Class<out PluginPage>?) {
    }

    override fun startPluginPage(pageClass: Class<out PluginPage>?, intent: Intent?) {
    }

    override fun startPluginPageForResult(
        pageClass: Class<out PluginPage>?,
        requestCode: Int,
        callback: ActivityResultCallback?
    ) {
    }

    override fun startPluginPageForResult(
        pageClass: Class<out PluginPage>?,
        requestCode: Int,
        intent: Intent?,
        callback: ActivityResultCallback?
    ) {
    }

    override fun <T : Any?> putData(key: Key<T>?, data: T) {
    }

    override fun <T : Any?> putWeakData(key: Key<T>?, data: T) {
    }

    override fun startActivity(intent: Intent?) {
    }

    override fun startActivityForResult(intent: Intent?, requestCode: Int) {
    }

    override fun startActivityForResult(intent: Intent?, requestCode: Int, options: Bundle?) {
    }

    override fun overridePendingTransition(enterAnim: Int, exitAnim: Int) {
    }

    override fun setResult(resultCode: Int, data: Intent?) {
    }

    override fun setVisible(visible: Boolean) {
    }

    override fun moveTaskToBack(nonRoot: Boolean): Boolean {
        return false
    }

    override fun setTitle(title: CharSequence?) {
    }

    override fun setTitle(titleId: Int) {
    }

    override fun setTaskDescription(taskDescription: ActivityManager.TaskDescription?) {
    }

    override fun runOnUiThread(action: Runnable?) {
    }

    override fun startActionMode(callback: ActionMode.Callback?): ActionMode? {
        return null
    }

    override fun startActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? {
        return null
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent?): Boolean {
        return false
    }

    override fun dispatchPopulateAccessibilityEvent(event: AccessibilityEvent?): Boolean {
        return false
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        return false
    }

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        return false
    }

    override fun dispatchTrackballEvent(ev: MotionEvent?): Boolean {
        return false
    }

    override fun dispatchKeyShortcutEvent(event: KeyEvent?): Boolean {
        return false
    }

    override fun setContentView(layoutResID: Int) {
    }

    override fun setContentView(view: View?) {
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
    }

    override fun addContentView(view: View?, params: ViewGroup.LayoutParams?) {
    }

    override fun setFinishOnTouchOutside(finish: Boolean) {
    }

    override fun registerForContextMenu(view: View?) {
    }

    override fun unregisterForContextMenu(view: View?) {
    }

    override fun openContextMenu(view: View?) {
    }

    override fun closeContextMenu() {
    }

    override fun startSearch(
        initialQuery: String?,
        selectInitialQuery: Boolean,
        appSearchData: Bundle?,
        globalSearch: Boolean
    ) {
    }

    override fun triggerSearch(query: String?, appSearchData: Bundle?) {
    }

    override fun requestWindowFeature(featureId: Int): Boolean {
        return false
    }

    override fun setFeatureDrawableResource(featureId: Int, resId: Int) {
    }

    override fun setFeatureDrawableUri(featureId: Int, uri: Uri?) {
    }

    override fun setFeatureDrawable(featureId: Int, drawable: Drawable?) {
    }

    override fun setFeatureDrawableAlpha(featureId: Int, alpha: Int) {
    }

    override fun requestPermissions(permissions: Array<out String>?, requestCode: Int) {
    }
}