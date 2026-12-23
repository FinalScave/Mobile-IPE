package com.qiplat.develop.page.module.setting.editor

import com.rapid.api.component.widget.editor.ColorConfig
import com.rapid.api.component.widget.editor.ColorConfigGroup
import com.rapid.api.component.widget.editor.EditorAppearance
import com.rapid.api.component.widget.editor.EditorTheme
import com.rapid.util.Pair
import com.rapid.util.text.StringUtils
import java.io.File

class TempEditorTheme(
    private var appearance: EditorAppearance?,
    private var colorConfigGroups: MutableList<out ColorConfigGroup>?
) : EditorTheme {
    override fun getName(): String = "temp"

    override fun loadAppearance(appearance: EditorAppearance?) {
        this.appearance = appearance
    }

    override fun getAppearance(): EditorAppearance? = appearance

    override fun loadColorConfigs(configGroups: MutableList<out ColorConfigGroup>?) {
        this.colorConfigGroups = configGroups
    }

    override fun findParentColor(
        parentGroupId: String?,
        parentKey: String?
    ): Pair<ColorConfigGroup, ColorConfig>? {
        colorConfigGroups?.let {
            for (group in it) {
                if (StringUtils.isEqual(group.getLanguageId(), parentGroupId)) {
                    for (item in group.getConfigItems()) {
                        if (StringUtils.isEqual(item.key, parentKey)) {
                            return Pair(group, item)
                        }
                    }
                }
            }
        }
        return null
    }

    override fun findColorConfig(id: String?): ColorConfigGroup? {
        colorConfigGroups?.let {
            for (group in it) {
                if (StringUtils.isEqual(group.getLanguageId(), id)) {
                    return group
                }
            }
        }
        return null
    }

    override fun getColorConfigs(): MutableList<out ColorConfigGroup>? = colorConfigGroups

    override fun getThemeDir(): File? = null

    override fun save() { }

    override fun copy(newThemeDir: File?): EditorTheme? = null
}
