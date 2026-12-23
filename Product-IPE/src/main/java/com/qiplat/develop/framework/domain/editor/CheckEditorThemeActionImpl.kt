package com.qiplat.develop.framework.domain.editor

import com.qiplat.develop.R
import com.qiplat.develop.framework.PrivatePath
import com.rapid.api.component.widget.editor.EditorTheme
import com.rapid.api.ext.file.PublicPath
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.api.framework.domain.editor.CheckEditorThemeAction
import com.rapid.util.android.AssetUtils
import org.json.JSONException
import java.io.File
import java.io.IOException

class CheckEditorThemeActionImpl : BaseObject(), CheckEditorThemeAction {

    override fun perform() {
        try {
            val context = getApplicationContext()

            val sharedPreferences = sharedPreferences
            val themeDirPath = systemPath.getPrivatePath(PrivatePath.EDITOR_THEMES)

            val lightThemeName = context.getString(R.string.name_editor_theme_default_light)
            val darkThemeName = context.getString(R.string.name_editor_theme_default_dark)
            val lightThemePath = themeDirPath + File.separator + lightThemeName
            val darkThemePath = themeDirPath + File.separator + darkThemeName

            // 亮色主题
            val lightThemeDir = File(lightThemePath)
            if (!lightThemeDir.exists()) {
                lightThemeDir.mkdirs()
                val themeFile = File(lightThemeDir, EditorTheme.THEME_FILE_NAME)
                AssetUtils.copyAsset(context, "themes/editor-light.ref", themeFile)
            }
            if (sharedPreferences.getString(AppSettingKeys.THEME_EDITOR_LIGHT) == null) {
                sharedPreferences.putString(
                    AppSettingKeys.THEME_EDITOR_LIGHT,
                    lightThemePath
                )
                sharedPreferences.commit()
            }
            // 暗色主题
            val darkThemeDir = File(darkThemePath)
            if (!darkThemeDir.exists()) {
                darkThemeDir.mkdirs()
                val themeFile = File(darkThemeDir, EditorTheme.THEME_FILE_NAME)
                AssetUtils.copyAsset(context, "themes/editor-dark.ref", themeFile)
            }
            if (sharedPreferences.getString(AppSettingKeys.THEME_EDITOR_DARK) == null) {
                sharedPreferences.putString(
                    AppSettingKeys.THEME_EDITOR_DARK,
                    darkThemePath
                )
                sharedPreferences.commit()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
}