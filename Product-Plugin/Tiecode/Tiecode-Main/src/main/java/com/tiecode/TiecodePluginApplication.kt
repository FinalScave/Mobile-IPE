package com.tiecode

import cn.tiecode.R
import cn.tiecode.android.event.TieAppLogReceiverEvent
import cn.tiecode.android.event.TieAppWindowEvent
import cn.tiecode.android.maven.util.MavenUtils
import cn.tiecode.android.menu.code.MakeDrawableMenuAction
import cn.tiecode.android.menu.code.ModifyProjectMenuAction
import cn.tiecode.android.project.TiecodeAppProjectManager
import cn.tiecode.android.project.excepion.ExceptionTranslatorServiceImpl
import cn.tiecode.api.TiecodeApiKeys
import cn.tiecode.api.android.TiecodeAndroidApiKeys
import cn.tiecode.foundation.framework.CryptoServiceImpl
import cn.tiecode.foundation.lang.tie.color.TieColorConfigGroup
import cn.tiecode.foundation.menu.code.ClearCacheMenuAction
import cn.tiecode.foundation.menu.code.CryptoMenuAction
import cn.tiecode.foundation.menu.code.InstallShengLibMenuAction
import cn.tiecode.foundation.menu.code.MakeShengLibMenuAction
import cn.tiecode.foundation.menu.code.ManageShengLibMenuAction
import cn.tiecode.foundation.menu.editor.AddEventMenuAction
import cn.tiecode.foundation.menu.editor.DesignLayoutMenuAction
import cn.tiecode.foundation.project.option.ImportLibOption
import cn.tiecode.foundation.tool.TiecodeSdkImpl
import cn.tiecode.foundation.util.ContextLocal
import cn.tiecode.html.project.TiecodeHtmlProjectManager
import com.rapid.api.Platform
import com.rapid.api.framework.common.CommonEventKeys
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.domain.DomainEventKeys
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.framework.program.android.DvmPluginDescriptor
import com.rapid.framework.program.android.app.AndroidPlugin
import com.rapid.util.android.ContextUtils
import com.tiecode.setting.TiecodeSettingsBuilder
import com.tiecode.setting.TlbSettingBuilder
import com.tiecode.setting.android.AndroidSettingsBuilder

class TiecodePluginApplication : AndroidPlugin() {

    override fun onInit(descriptor: DvmPluginDescriptor?) {
        framework.registerService(
            TiecodeAndroidApiKeys.PROVIDER_EXCEPTION_TRANSLATOR,
            ExceptionTranslatorServiceImpl()
        )
        framework.registerService(
            TiecodeApiKeys.PROVIDER_CRYPTO,
            CryptoServiceImpl()
        )
        val tools = getService(ProjectServiceKeys.TOOLCHAIN)
        tools.setTool(TiecodeApiKeys.TIECODE_SDK, TiecodeSdkImpl())

        framework.addEvent(CommonEventKeys.LOG_RECEIVER, TieAppLogReceiverEvent())
        getService(CommonServiceKeys.INTENT_LAUNCH).add(ImportLibOption())
        // 设置
        getService(CommonServiceKeys.SETTINGS).apply {
            add(TiecodeSettingsBuilder())
            add(AndroidSettingsBuilder())
            add(TlbSettingBuilder())
        }
        // 项目管理器
        Platform.getProjectFramework().apply {
            val appProjectManager = TiecodeAppProjectManager()
            appProjectManager.addEvent(DomainEventKeys.WINDOW, TieAppWindowEvent())
            registerManager(appProjectManager)
            registerManager(TiecodeHtmlProjectManager())
        }
        // 菜单
        getService(DomainServiceKeys.EDITOR_CODE_MENU).apply {
            registerMenuAction(DesignLayoutMenuAction())
            registerMenuAction(AddEventMenuAction())
        }
        getService(DomainServiceKeys.MENU).apply {
            registerMenuAction(InstallShengLibMenuAction())
            registerMenuAction(ClearCacheMenuAction())
            registerMenuAction(MakeShengLibMenuAction())
            registerMenuAction(ManageShengLibMenuAction())
            registerMenuAction(CryptoMenuAction())
            registerMenuAction(ModifyProjectMenuAction())
            registerMenuAction(MakeDrawableMenuAction())
        }
        getService(ProjectServiceKeys.FILE_MENU).apply {
            registerMenuAction(cn.tiecode.foundation.menu.file.ManageShengLibMenuAction())
        }
        // 代码界面工具页
        //getService(DomainServiceKeys.PAGE).registerToolPageFactory(LayoutVarToolPageFactory())
        // 主题
        getService(DomainServiceKeys.EDITOR_THEME).addColorConfigGroup(TieColorConfigGroup())

        // 远程依赖
        MavenUtils.init()
    }

    override fun onUiVisible() {
        super.onUiVisible()
        val context = ContextLocal.currentContext()
        val iconProvider = getService(CommonServiceKeys.ICON)
        iconProvider.putIcon(
            TiecodeApiKeys.ICON_ANNOTATION_ANDROID_LIB,
            ContextUtils.getDrawable(context, R.drawable.ic_tiecode_annotation_jar)
        )
        iconProvider.putIcon(
            TiecodeApiKeys.ICON_ANNOTATION_ANDROID_SOURCE,
            ContextUtils.getDrawable(context, R.drawable.ic_tiecode_annotation_java)
        )
        iconProvider.putIcon(
            TiecodeApiKeys.ICON_ANNOTATION_ANDROID_RESOURCES,
            ContextUtils.getDrawable(context, R.drawable.ic_tiecode_annotation_resources)
        )
    }
}
