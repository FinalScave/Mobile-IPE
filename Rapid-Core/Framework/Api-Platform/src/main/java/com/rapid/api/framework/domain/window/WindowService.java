package com.rapid.api.framework.domain.window;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.web.WebViewWindow;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.WindowFactory;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.domain.WindowServiceAssembler;

/**
 * 多窗口提供器
 */
@ExtendBy(ExtensionPoints.WINDOW_FACTORY)
@AssembleBy(WindowServiceAssembler.class)
public interface WindowService extends Service {
    /**
     * 注册窗口创建器
     * @param channel 频道(决定以什么形态打开窗口)
     * @param factory 具体的创建器
     */
    void registerWindowFactory(String channel, WindowFactory factory);

    /**
     * 通过虚拟文件创建Window
     * @param channel 频道
     */
    Window createWindow(VirtualFile virtualFile, String channel);

    /**
     * 打开指定虚拟文件，得到Window
     */
    Window openVirtualFile(VirtualFile virtualFile);

    /**
     * 以指定频道形式打开指定虚拟文件，得到Window
     */
    Window openVirtualFile(VirtualFile virtualFile, String channel);

    /**
     * 创建一个编辑器对象
     */
    Editor createEditor();

    /**
     * 创建一个WebView窗口
     */
    WebViewWindow createWebView();
}
