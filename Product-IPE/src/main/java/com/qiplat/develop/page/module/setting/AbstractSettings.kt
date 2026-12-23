package com.qiplat.develop.page.module.setting

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import com.rapid.api.component.page.setting.SettingsPage
import com.rapid.api.component.widget.item.ISettingGroupView
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.setting.SettingsService
import com.rapid.android.ui.app.RapidBackActivity
import com.rapid.android.ui.widget.setting.SettingGroupView
import com.rapid.android.ui.widget.setting.TextArrowItemView

abstract class AbstractSettings : RapidBackActivity(), SettingsPage {
    companion object {
        const val ITEM_TITLE = "@itemTitle"
        const val BUILDER_ID = "@builderId"
    }

    private lateinit var settingsService: SettingsService

    abstract fun getSettingsContainer(): ViewGroup

    abstract fun getBuilderId(): String?

    abstract fun getSubSettingsClass(): Class<out AbstractSettings>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.settingsService = getService(CommonServiceKeys.SETTINGS)
    }

    override fun getOrAddSettingGroup(groupName: String): ISettingGroupView {
        val settingsContainer = getSettingsContainer()
        val count = settingsContainer.childCount
        for (i in 0..count) {
            val view = settingsContainer.getChildAt(i)
            // 如果已经添加过 group 则直接返回
            if (view is ISettingGroupView && view.title == groupName) {
                return view
            }
        }
        val groupView = SettingGroupView(this)
        groupView.setTitle(groupName)
        settingsContainer.addView(groupView)
        return groupView
    }

    override fun getOrAddSettingGroup(context: Context, groupName: Int): ISettingGroupView {
        return getOrAddSettingGroup(context.getString(groupName))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, `data`: Intent?) {
        super.onActivityResult(requestCode, resultCode, `data`)
        val builderId = getBuilderId() ?: return
        // 回调当前设置项构建器
        val currentBuilder = settingsService.getBuilder(builderId)
        currentBuilder?.onActivityResult(requestCode, resultCode, `data`)
        // 回调子设置项构建器
        val builders = settingsService.getChildBuilders(builderId)
        builders.forEach {
            val asSubSettingsInfo = it.asSubSettingsInfo
            if (asSubSettingsInfo == null) {
                if (it.parentId == builderId) {
                    it.onActivityResult(requestCode, resultCode, `data`)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val builderId = getBuilderId() ?: return
        // dispose 当前设置项构建器
        val currentBuilder = settingsService.getBuilder(builderId)
        currentBuilder?.dispose()
        // dispose 子设置项构建器
        val builders = settingsService.getChildBuilders(builderId)
        builders.forEach {
            val asSubSettingsInfo = it.asSubSettingsInfo
            if (asSubSettingsInfo == null) {
                if (it.parentId == builderId) {
                    it.dispose()
                }
            }
        }
    }

    protected fun buildSettings() {
        val builderId = getBuilderId() ?: return
        // 通过当前设置项构建器构建
        val currentBuilder = settingsService.getBuilder(builderId)
        currentBuilder?.build(this)
        // 通过子设置项构建器构建
        val builders = settingsService.getChildBuilders(builderId)
        builders.forEach { builder ->
            val asSubSettingsInfo = builder.asSubSettingsInfo
            if (asSubSettingsInfo == null) {
                // 如果 AsSubSettingsInfo 为空，则说明是在当前页面直接构建，而不是作为子页面
                if (builder.parentId == builderId) {
                    builder.build(this)
                }
            } else {
                // 如果 AsSubSettingsInfo 不为空，则在当前页面指定Group添加子设置项，并设置事件，让用户点击后跳转至新的设置页面
                val title = asSubSettingsInfo.name
                val settingGroup = getOrAddSettingGroup(asSubSettingsInfo.group)
                val item = TextArrowItemView(this)
                item.title = title
                item.description = asSubSettingsInfo.description
                item.setOnClickListener { _ ->
                    val intent = Intent(this, getSubSettingsClass())
                    intent.putExtra(ITEM_TITLE, title)
                    intent.putExtra(BUILDER_ID, builder.id)
                    mStartActivity(intent)
                }
                settingGroup.addArrowItem(item)
            }
        }
    }
}
