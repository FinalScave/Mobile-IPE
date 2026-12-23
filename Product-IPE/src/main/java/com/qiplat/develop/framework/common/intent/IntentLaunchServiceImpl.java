package com.qiplat.develop.framework.common.intent;

import android.net.Uri;

import com.rapid.api.ext.framework.ReducibleListRegistry;
import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.rapid.api.framework.common.intent.IntentLaunchService;

import java.util.List;

public class IntentLaunchServiceImpl extends ReducibleListRegistry<IntentLaunchHandler>
        implements IntentLaunchService {

    public IntentLaunchServiceImpl() {
        list.add(new ImportingProjectHandler());
        list.add(new ImportingPluginHandler());
        list.add(new ImportingEditorThemeHandler());
        list.add(new InstallingApk1Handler());
        list.add(new ContentBrowsingHandler());
    }

    // 这里重写add方法，保证内部添加的打开方式永远处于最低优先级
    @Override
    public synchronized void add(IntentLaunchHandler item) {
        list.add(0, item);
    }

    @Override
    public IntentLaunchHandler getAvailableHandler(String path) {
        List<IntentLaunchHandler> options = getAll();
        for (IntentLaunchHandler option : options) {
            if (option.canHandleFile(path)) {
                return option;
            }
        }
        return null;
    }

    @Override
    public IntentLaunchHandler getAvailableHandler(Uri uri) {
        List<IntentLaunchHandler> options = getAll();
        for (IntentLaunchHandler option : options) {
            if (option.canHandleFile(uri)) {
                return option;
            }
        }
        return null;
    }
}
