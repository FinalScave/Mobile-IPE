package com.rapid.api.framework.common;

import com.rapid.api.framework.common.quick.OpenFileSelectorAction2;
import com.rapid.framework.data.Key;
import com.rapid.api.framework.common.quick.OpenBrowserAction;
import com.rapid.api.framework.common.quick.OpenConsoleAction;
import com.rapid.api.framework.common.quick.OpenFileSelectorAction;
import com.rapid.api.framework.common.startup.EnsureNoMediaAction;
import com.rapid.api.framework.common.theme.GotoDarkModeAction;
import com.rapid.api.framework.common.theme.GotoLightModeAction;

public interface CommonActionKeys {
    /**
     * 打开控制台
     */
    Key<OpenConsoleAction> OPEN_CONSOLE = new Key<>(OpenConsoleAction.class);
    /**
     * 打开文件选择器
     */
    Key<OpenFileSelectorAction> OPEN_FILE_SELECTOR = new Key<>(OpenFileSelectorAction.class);
    /**
     * 打开文件选择器
     */
    Key<OpenFileSelectorAction2> OPEN_FILE_SELECTOR2 = new Key<>(OpenFileSelectorAction2.class);
    /**
     * 打开浏览器
     */
    Key<OpenBrowserAction> OPEN_BROWSER = new Key<>(OpenBrowserAction.class);

    /**
     * 切换到白天模式
     */
    Key<GotoLightModeAction> GOTO_LIGHT_MODE = new Key<>(GotoLightModeAction.class);

    /**
     * 切换到夜间模式
     */
    Key<GotoDarkModeAction> GOTO_DARK_MODE = new Key<>(GotoDarkModeAction.class);

    /**
     * 检查.nomedia文件
     */
    Key<EnsureNoMediaAction> CHECK_NO_MEDIA = new Key<>(EnsureNoMediaAction.class);
}
