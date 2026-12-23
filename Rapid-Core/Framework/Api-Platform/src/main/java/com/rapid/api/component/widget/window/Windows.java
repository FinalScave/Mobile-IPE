package com.rapid.api.component.widget.window;

import com.rapid.api.framework.domain.window.TabMenuAction;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.service.menu.MenuService;

import java.util.List;

/**
 * 多窗口视图容器接口
 * @author Scave
 */
public interface Windows extends Navigable {

    /**
     * 打开一个窗口，如果虚拟文件已经被打开，则会直接跳至对应窗口，而不是打开新的窗口
     *
     * @param virtualFile 虚拟文件
     */
    Window openWindow(VirtualFile virtualFile);

    /**
     * 以指定形态打开一个窗口<br>
     * 需要注意的是如果虚拟文件已经被打开，则会直接跳至对应窗口(即便频道不同)，而不是打开新的窗口
     *
     * @param virtualFile 虚拟文件
     */
    Window openWindow(VirtualFile virtualFile, String channel);

    /**
     * 判断是否已打开指定虚拟文件
     *
     * @param virtualFile 虚拟文件
     */
    boolean hadOpened(VirtualFile virtualFile);

    /**
     * 更新指定虚拟文件
     *
     * @param oldVirtualFile 原来的虚拟文件
     * @param newVirtualFile 新的虚拟文件
     */
    void updateVirtualFile(VirtualFile oldVirtualFile, VirtualFile newVirtualFile);

    /**
     * 移除所有Window
     *
     */
    void removeAllWindows();

    /**
     * 移除某个Window之外的所有Window
     *
     * @param window 不移除的Window
     */
    void removeWindowsExclude(Window window);

    /**
     * 移除指定Window
     *
     * @param window Window实例
     */
    void removeWindow(Window window);

    /**
     * 通过虚拟文件移除指定窗口
     *
     * @param virtualFile 虚拟文件
     */
    void removeWindow(VirtualFile virtualFile);

    /**
     * 通知当前窗口执行保存操作
     */
    void saveActive();

    /**
     * 通知所有窗口执行保存曹组
     */
    void saveAll();

    /**
     * 关闭所有窗口
     */
    void closeAll();

    /**
     * 显示Banner
     * @param level Banner的通知级别
     * @param banner 需要显示的Banner
     */
    void showBanner(NotificationLevel level, Banner banner);

    /**
     * 显示Banner
     * @param level Banner的通知级别
     * @param banner 需要显示的Banner
     * @param time 显示该时长后关闭Banner
     */
    void showBanner(NotificationLevel level, Banner banner, long time);

    /**
     * Banner是否正在显示
     */
    boolean isBannerShowing();

    /**
     * 隐藏Banner
     */
    void hideBanner();

    /**
     * 获取已打开的虚拟文件获取多窗口视图实例
     *
     * @param virtualFile 虚拟文件
     * @return 返回对应的视图实例
     */
    Window findWindow(VirtualFile virtualFile);

    /**
     * 获取当前编辑器实例
     *
     * @return 返回当前编辑器实例
     */
    Window getActiveWindow();

    /**
     * 获取已打开的窗口集合
     *
     * @return 窗口集合
     */
    List<Window> getWindowList();

    /**
     * 获取已打开页面的数量
     *
     * @return 返回页面数量
     */
    int getWindowCount();

    /**
     * 设置窗口创建器
     *
     */
    void setWindowFactory(ChanneledWindowFactory factory);

    /**
     * 设置Tab栏菜单提供器
     * @param menuProvider TabMenuProvider实例
     */
    void setTabMenus(MenuService<? extends TabMenuAction> menuProvider);

    /**
     * 设置窗口生命周期监听器
     *
     * @param lifecycleListener WindowLifecycleListener 实例
     */
    void setWindowLifecycleListener(WindowLifecycleListener lifecycleListener);

    /**
     * 设置键盘状态改变时监听器
     *
     * @param keyboardChangedListener OnKeyboardChangedListener实例
     */
    void setOnKeyboardChangeListener(OnKeyboardChangeListener keyboardChangedListener);

    public interface WindowLifecycleListener {
        void onWindowAdd(Window window);
        void onWindowRemove(Window window);
        void onWindowSelect(Window window);
    }

    /**
     * 键盘状态发生改变时触发该事件
     */
    public interface OnKeyboardChangeListener {
        void onKeyboardChange(boolean isShow);
    }

    public interface ChanneledWindowFactory {
        Window createWindow(VirtualFile virtualFile, String channel);
    }
}
