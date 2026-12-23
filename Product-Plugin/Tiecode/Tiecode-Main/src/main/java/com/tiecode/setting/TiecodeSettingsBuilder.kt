package com.tiecode.setting

import cn.tiecode.foundation.lang.tie.TiecodeLanguage
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageEngine
import cn.tiecode.foundation.lang.tie.operator.TiecodeOperatorProvider
import cn.tiecode.foundation.project.TiecodeProjectManager
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.qiplat.open.ui.widget.input.QiTextInputField
import com.rapid.api.component.page.setting.SettingsPage
import com.rapid.api.component.widget.item.ITextArrowItemView
import com.rapid.api.framework.common.setting.AsSubSettingsInfo
import com.rapid.api.framework.common.setting.BaseSettingsBuilder

class TiecodeSettingsBuilder : BaseSettingsBuilder() {
    companion object {
        const val ID = "Tiecode"
        const val KEY_SAVE_INTERVAL = "TIECODE_SAVE_INTERVAL"
        const val KEY_OPERATORS = "TIECODE_OPERATORS"
        const val KEY_YELLOWERROR = "TIECODE_YELLOWERROR"
        const val KEY_CODEDIAGNOSIS = "TIECODE_CODEDIAGNOSIS"
        const val KEY_USESHIZUKU = "TIECODE_USESHIZUKU"
    }

    private var customOperatorItem: ITextArrowItemView? = null

    override fun dispose() {
        this.customOperatorItem = null
    }

    override fun getParentId(): String = ID_ROOT

    override fun getId(): String = ID

    override fun getAsSubSettingsInfo(): AsSubSettingsInfo {
        return AsSubSettingsInfo(
            "项目管理器",
            "中文系列项目管理器",
            "项目管理器相关设置"
        )
    }

    override fun build(page: SettingsPage) {
        val generalGroup = page.getOrAddSettingGroup("通用配置")
        val warnGroup = page.getOrAddSettingGroup("警告配置")
        val installGroup = page.getOrAddSettingGroup("安装配置")
        //自动保存文件
        /*generalGroup.addArrowItem("定时保存文件", "每间隔保存一次文件", "") {
            showModifyAutoSaveConfigDialog()
        }*/
        //自定义符号栏
        var operators = sharedPreferences.getString(KEY_OPERATORS)
        if (operators == null) {
            operators = String(TiecodeOperatorProvider.TIECODE_DEF_OPS)
            sharedPreferences?.run {
                putString(
                    KEY_OPERATORS,
                    operators
                )
                commit()
            }
        }
        customOperatorItem = generalGroup.addArrowItem("自定义符号栏", operators, "") {
            showOperatorInputDialog()
        }

        //是否显示编译器警告
        val isShowYellowError = sharedPreferences.getBoolean(KEY_YELLOWERROR, true)
        //是否开启代码实时诊断
        val isRealTimeDiagnosis = sharedPreferences.getBoolean(KEY_CODEDIAGNOSIS, true)
        warnGroup.addSwitchItem(
            "实时代码诊断",
            "是否在开发中实时显示代码诊断信息",
            KEY_CODEDIAGNOSIS,
            isRealTimeDiagnosis
        ) { _, isChecked ->
            // 这里要去动态调整TiecodeLanguageEngine是否开启实时代码检测
            setTiecodeRealTimeLint(isChecked)
        }
        warnGroup.addSwitchItem("显示编译器警告","是否显示开发过程中的编译器黄色警告", KEY_YELLOWERROR, isShowYellowError)

        //是否使用Shizuku静默安装
        val isUseShizukuInstall = sharedPreferences.getBoolean(KEY_USESHIZUKU,true)
        installGroup.addSwitchItem("Shizuku静默安装","是否使用Shizuku静默安装应用", KEY_USESHIZUKU, isUseShizukuInstall)
    }

    /*private fun showModifyAutoSaveConfigDialog() {
        val dialog = QiBottomTextInputDialog.make(activity)
        dialog.setTitle("输入保存文件间隔")
        dialog.setInputTitle("输入保存文件间隔(单位秒)")
        dialog.setInputHint("保存文件间隔(0为不自动保存文件)")
        dialog.setText(sharedPreferences?.getInt(KEY_SAVE_INTERVAL, 0).toString())
        dialog.setPositiveButton("确定") {
            sharedPreferences?.runCatching {
                putInt(
                    KEY_SAVE_INTERVAL,
                    dialog.getText().toInt()
                )
                commit()
            }
            dialog.dismiss()
        }
    }*/

    private fun setTiecodeRealTimeLint(useRealTimeLint: Boolean) {
        projectFramework.forEachManager {
            (it as? TiecodeProjectManager)?.apply {
                val engine =
                    languageManager.getEngine(TiecodeLanguage.ID) as TiecodeLanguageEngine
                val tiecodeEngine = languageManager.getEngine(TiecodeLanguage.ID)
                if (tiecodeEngine is TiecodeLanguageEngine) {
                    tiecodeEngine.setRealTimeLint(useRealTimeLint)
                }
            }
        }
    }

    private fun showOperatorInputDialog() {
        val activity = getActivity()
        val view = QiTextInputField(activity)
        view.setTitle("输入符号")
        val oldOperators = sharedPreferences.getString(KEY_OPERATORS)
            ?: String(TiecodeOperatorProvider.TIECODE_DEF_OPS)
        view.setText(oldOperators)
        val dialog = QiBottomDialog.make(activity)
        dialog.setTitle("输入符号")
        dialog.setContentView(view)
        dialog.setPositiveButton("确定") {
            val text: String = view.getText()
            customOperatorItem?.description = text
            sharedPreferences?.run {
                putString(
                    KEY_OPERATORS,
                    text
                )
                commit()
            }
            TiecodeOperatorProvider.operators = text.toCharArray()
            dialog.dismiss()
        }
        dialog.show()
    }
}
