package com.qiplat.develop.framework.domain.window

import android.util.ArrayMap
import com.rapid.android.ui.widget.editor.QiCodeEditor
import com.rapid.android.ui.widget.window.ActionGuideWindowView
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.component.widget.web.WebViewWindow
import com.rapid.api.component.widget.window.Window
import com.rapid.api.component.widget.window.WindowFactory
import com.rapid.api.ext.framework.BaseService
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.api.framework.domain.window.WindowService
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.project.event.ProjectFileEvent
import com.rapid.framework.annotation.Desc
import com.rapid.framework.extension.Reducible
import com.rapid.framework.vfs.VirtualFile
import com.rapid.util.collection.MapUtils
import studio.mediaview.web.SimpleWebViewWindow

class WindowServiceImpl : BaseService(), WindowService, Reducible {

    private val windowFactoryMap: MutableMap<@Desc("Channel") String, WindowFactory> = ArrayMap()
    private val defaultFactory = WindowFactory { QiCodeEditor(activity) }

    init {
        registerWindowFactory(Window.CHANNEL_DEFAULT, defaultFactory)
        registerWindowFactory(ActionGuideWindowView.CHANNEL_ACTION_GUIDE) {
            ActionGuideWindowView(activity)
        }

        framework.addEvent(ProjectEventKeys.FILE, object : ProjectFileEvent {
            override fun beforeRenaming(virtualFile: VirtualFile) {
            }

            override fun afterRenaming(oldVirtualFile: VirtualFile, newVirtualFile: VirtualFile) {
                getData(DomainDataKeys.WINDOWS)?.updateVirtualFile(oldVirtualFile, newVirtualFile)
            }

            override fun beforeCreation(parent: VirtualFile?, filename: String?) {
            }

            override fun afterCreation(parent: VirtualFile, virtualFile: VirtualFile) {
            }

            override fun beforeDeletion(virtualFile: VirtualFile?) {
            }

            override fun afterDeletion(virtualFile: VirtualFile) {
                getData(DomainDataKeys.WINDOWS)?.removeWindow(virtualFile)
            }
        })
    }

    override fun registerWindowFactory(channel: String, factory: WindowFactory) {
        windowFactoryMap[channel] = factory
    }

    override fun createWindow(virtualFile: VirtualFile, channel: String?): Window? {
        val factory = windowFactoryMap[channel] ?: defaultFactory
        return factory.create(virtualFile)
    }

    override fun openVirtualFile(virtualFile: VirtualFile): Window {
        return openVirtualFile(virtualFile, Window.CHANNEL_DEFAULT)
    }

    override fun openVirtualFile(virtualFile: VirtualFile, channel: String?): Window {
        return getData(DomainDataKeys.WINDOWS).openWindow(virtualFile, channel)
    }

    override fun createEditor(): Editor {
        val editor = QiCodeEditor(activity)
        return editor
    }

    override fun createWebView(): WebViewWindow {
        return SimpleWebViewWindow(activity)
    }

    override fun reduceBy(classLoader: ClassLoader?) {
        MapUtils.removeAll(windowFactoryMap) { _, arg2 -> arg2.javaClass.classLoader == classLoader }
    }
}