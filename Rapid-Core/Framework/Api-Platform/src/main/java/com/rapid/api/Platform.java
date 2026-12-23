package com.rapid.api;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.rapid.api.component.page.ActivityResultCallback;
import com.rapid.api.component.widget.selector.FileSelector;
import com.rapid.api.ext.vfs.AndroidUriVirtualFileSystem;
import com.rapid.api.ext.vfs.DocumentFileVirtualFileSystem;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.ArgumentsAdapter;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.SystemPath;
import com.rapid.framework.data.notification.NotificationManager;
import com.rapid.framework.vfs.VirtualFileSystems;
import com.rapid.framework.extension.DefaultExtensionManager;
import com.rapid.framework.extension.ExtensionManager;
import com.rapid.framework.service.Service;
import com.rapid.util.TypeUtils;
import com.rapid.util.function.Consumer;

public final class Platform {
    private final static Platform INSTANCE = new Platform();

    private final ExtensionManager extensionManager;

    private Platform() {
        this.extensionManager = new DefaultExtensionManager();
        VirtualFileSystems.getInstance().addVirtualFileSystem(AndroidUriVirtualFileSystem.getInstance());
        VirtualFileSystems.getInstance().addVirtualFileSystem(DocumentFileVirtualFileSystem.getInstance());
    }

    public static ContextFramework getFramework() {
        return Rapid.getInstance();
    }

    public static <T extends Service> T getService(Key<T> key) {
        return getFramework().getService(key);
    }

    public static <T extends Service> void withService(Key<T> key, Consumer<T> consumer) {
        getFramework().withService(key, consumer);
    }

    public static <T> T getData(Key<T> key) {
        return getFramework().getData(key);
    }

    public static Activity getActivity() {
        return Rapid.getInstance().getData(CommonDataKeys.ACTIVITY);
    }

    public static Context getApplicationContext() {
        return Rapid.getInstance().getData(CommonDataKeys.APPLICATION_CONTEXT);
    }

    public static CredentialManager getCredentialManager() {
        return getService(CommonServiceKeys.CREDENTIAL);
    }

    public static ExtensionManager getExtensionManager() {
        return INSTANCE.extensionManager;
    }

    public static NotificationManager getNotificationManager() {
        return Rapid.getInstance().getNotificationManager();
    }

    public static SharedPreferences getSharedPreferences() {
        return Rapid.getInstance().getSharedPreferences();
    }

    public static SystemPath getSystemPath() {
        return Rapid.getInstance().getSystemPath();
    }

    public static Logger getLogger() {
        return getData(CommonDataKeys.LOGGER);
    }

    public static ProjectFramework getProjectFramework() {
        return getFramework().getFramework(Unit.Keys.PROJECT);
    }

    public static Project getProject() {
        return Rapid.getInstance().getData(ProjectDataKeys.PROJECT);
    }

    public static void runUI(Runnable runnable) {
        getActivity().runOnUiThread(runnable);
    }

    public static void openFileSelector(String[] suffixes, FileSelector.FileCallback callback) {
        getService(CommonServiceKeys.QUICK_PAGE).openFileSelector(suffixes, callback);
    }

    public static void openFileSelector(String[] suffixes, int mode, FileSelector.FileCallback callback) {
        getService(CommonServiceKeys.QUICK_PAGE).openFileSelector(suffixes, mode, callback);
    }

    public static void openConsole(String command) {
        getService(CommonServiceKeys.QUICK_PAGE).openConsole(command);
    }

    public static void openBrowser(String url) {
        getService(CommonServiceKeys.QUICK_PAGE).openBrowser(url);
    }

    public static void startActivityForResult(Intent intent, int requestCode, ActivityResultCallback callback) {
        getService(CommonServiceKeys.QUICK_PAGE).startActivityForResult(intent, requestCode, callback);
    }

    public static void executeCommand(String commandId, Arguments args) {
        getService(CommonServiceKeys.COMMAND).executeCommand(commandId, args);
    }

    public static void executeCommand(String commandId, Object args) {
        CommandService commandService = getService(CommonServiceKeys.COMMAND);
        if (args == null) {
            commandService.executeCommand(commandId, null);
        } else {
            ArgumentsAdapter<?> adapter = commandService.getArgumentsAdapter(args.getClass());
            if (adapter == null) {
                throw new RuntimeException("Cannot executeCommand with arg: " + args);
            }
            commandService.executeCommand(commandId, adapter.adapt(TypeUtils.cast(args)));
        }
    }
}
