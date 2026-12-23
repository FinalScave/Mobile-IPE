package com.qiplat.develop.framework.domain.editor

import android.net.Uri
import com.qiplat.develop.AppConfig
import com.qiplat.develop.framework.AtomicAbilityController
import com.qiplat.develop.framework.PrivatePath
import com.qiplat.develop.framework.domain.editor.color.BasicColorConfigGroup
import com.qiplat.develop.framework.domain.editor.color.GeneralColorConfigGroup
import com.rapid.api.Platform
import com.rapid.api.component.widget.editor.ColorConfigGroup
import com.rapid.api.component.widget.editor.EditorTheme
import com.rapid.api.component.widget.editor.LocalEditorTheme
import com.rapid.api.ext.file.FileSuffixes
import com.rapid.api.ext.file.PublicPath
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.api.framework.domain.DomainActionKeys
import com.rapid.api.framework.domain.editor.EditorThemeService
import com.rapid.api.ext.framework.LazyService
import com.rapid.util.android.SAFUtils
import com.rapid.util.zip.ZipUtils
import java.io.File
import java.io.InputStream

class EditorThemeServiceImpl : LazyService(), EditorThemeService {

    private val colorConfigGroups: MutableList<ColorConfigGroup> = ArrayList()
    private val themes: MutableList<EditorTheme> = ArrayList()
    private lateinit var theme: EditorTheme

    init {
        Platform.getFramework().registerAction(
            DomainActionKeys.CHECK_EDITOR_THEME,
            CheckEditorThemeActionImpl()
        )
        addColorConfigGroup(GeneralColorConfigGroup())
        addColorConfigGroup(BasicColorConfigGroup())
    }

    override fun getThemes(): MutableList<EditorTheme> {
        return themes
    }

    override fun addTheme(theme: EditorTheme) {
        if (
            AtomicAbilityController.isProhibited(
                AppConfig.Feature.ENABLED_THEME_EDITOR_REGISTRATION,
                AtomicAbilityController.USURPATION_HIGH,
                "Unsupported to add EditorTheme: " + theme.name
            )
        ) {
            return
        }
        themes.add(theme)
    }

    override fun setTheme(theme: EditorTheme): Boolean {
        this.theme = theme
        return saveThemeConfig(theme.themeDir.path)
    }

    override fun setTheme(newThemePath: String): Boolean {
        this.theme = LocalEditorTheme(newThemePath, colorConfigGroups)
        return saveThemeConfig(newThemePath)
    }

    override fun doInitialize() {
        checkDefaultEditorThemes()
        scanLocalThemes()
        val sharedPreferences = Platform.getSharedPreferences()
        val appTheme = Platform.getService(CommonServiceKeys.APP_THEME).theme
        try {
            if (appTheme.isDarkTheme) {
                val path = sharedPreferences.getString(AppSettingKeys.THEME_EDITOR_DARK)
                if (path == null) {
                    this.theme = themes[0]
                } else {
                    this.theme = LocalEditorTheme(path, colorConfigGroups)
                }
            } else {
                val path = sharedPreferences.getString(AppSettingKeys.THEME_EDITOR_LIGHT)
                if (path == null) {
                    this.theme = themes[0]
                } else {
                    this.theme = LocalEditorTheme(path, colorConfigGroups)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            this.theme = themes[0]
        }
    }

    override fun addColorConfigGroup(colorConfigGroup: ColorConfigGroup) {
        colorConfigGroups.add(colorConfigGroup)
    }

    override fun getColorConfigGroups(): MutableList<out ColorConfigGroup> {
        return colorConfigGroups
    }

    override fun getTheme(): EditorTheme {
        return theme
    }

    override fun importTheme(path: String): Boolean {
        return try {
            val zipIn: InputStream = SAFUtils.getInputForPath(Platform.getActivity(), path)
            ZipUtils.unzipSteam(zipIn, systemPath.getPrivatePath(PrivatePath.EDITOR_THEMES))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun importTheme(uri: Uri): Boolean {
        return try {
            val contentResolver = Platform.getActivity().contentResolver
            val zipIn = contentResolver.openInputStream(uri)
            ZipUtils.unzipSteam(zipIn, systemPath.getPrivatePath(PrivatePath.EDITOR_THEMES))
            true;
        } catch (e: Exception) {
            e.printStackTrace()
            false;
        }
    }

    override fun exportTheme(): Boolean {
        val themeDirPath = theme.themeDir.path
        val exportPath = themeDirPath + FileSuffixes.EDITOR_THEME_PACKAGE
        try {
            ZipUtils.zipFile(File(themeDirPath), exportPath)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    override fun checkDefaultEditorThemes() {
        Platform.getFramework().performAction0(DomainActionKeys.CHECK_EDITOR_THEME)
    }

    private fun saveThemeConfig(path: String): Boolean {
        val sharedPreferences = Platform.getSharedPreferences()
        val themeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
        return if (themeProvider.isDarkTheme) {
            val ret = sharedPreferences.putString(AppSettingKeys.THEME_EDITOR_DARK, path)
            ret && sharedPreferences.commit()
        } else {
            val ret = sharedPreferences.putString(AppSettingKeys.THEME_EDITOR_LIGHT, path)
            ret && sharedPreferences.commit()
        }
    }

    private fun scanLocalThemes() {
        themes.clear()
        val themeDir = systemPath.getPrivatePath(PrivatePath.EDITOR_THEMES)
        val file = File(themeDir)
        file.listFiles()?.forEach {
            if (it.isDirectory && File(it, EditorTheme.THEME_FILE_NAME).exists()) {
                val theme = LocalEditorTheme(it, colorConfigGroups)
                addTheme(theme)
            }
        }
    }
}
