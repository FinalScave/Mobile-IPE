package com.rapid.android.ui.widget.window;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rapid.api.component.widget.window.StateRecoverable;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.WindowState;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.util.TypeUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.List;

public final class WindowPersistUtil {
    private final static String KEY_WINDOWS = "windows";
    private final static String KEY_ACTIVE_WINDOW = "activeWindow";

    public interface WindowPresentation {
        Window openWindow(String url, String channel);
    }

    public static void persistWindows(Windows windows, File outputFile) throws IOException {
        persistWindows(windows.getWindowList(), windows.getActiveWindow(), outputFile);
    }

    public static void persistWindows(List<Window> windows, Window activeWindow, File outputFile) throws IOException {
        Gson gson = new Gson();
        JsonObject root = new JsonObject();

        JsonArray windowsArray = new JsonArray();
        for (Window window : windows) {
            URI uri = window.getVirtualFile().asURI();
            if (uri == null) {
                continue;
            }
            WindowState state;
            if (window instanceof StateRecoverable) {
                state = ((StateRecoverable<?>) window).getState();
            } else {
                state = new WindowState();
            }
            state.url = uri.toString();
            state.channel = window.getChannel();
            JsonObject stateObj = gson.toJsonTree(state).getAsJsonObject();
            windowsArray.add(stateObj);
        }
        root.add(KEY_WINDOWS, windowsArray);

        if (activeWindow != null) {
            URI uri = activeWindow.getVirtualFile().asURI();
            if (uri != null) {
                root.addProperty(KEY_ACTIVE_WINDOW, uri.toString());
            }
        }

        FileUtils.writeFile(root.toString(), outputFile);
    }

    public static void resumeWindows(File stateInFile, WindowPresentation presentation) throws IOException {
        if (!stateInFile.exists()) {
            return;
        }
        Gson gson = new Gson();
        String text = FileUtils.readFile(stateInFile);
        if (text.isEmpty()){
            return;
        }
        JsonObject root = JsonParser.parseString(text).getAsJsonObject();
        if (root.isJsonNull()){
            return;
        }
        // 打开上次所有窗口
        JsonArray stateArr = root.getAsJsonArray(KEY_WINDOWS);
        if (stateArr == null) {
            return;
        }
        for (JsonElement state : stateArr) {
            JsonObject stateObj = (JsonObject) state;
            JsonElement urlElement = stateObj.get(WindowState.URL);
            if (urlElement == null) {
                continue;
            }
            String url = urlElement.getAsString();
            String channel = stateObj.get(WindowState.CHANNEL).getAsString();
            Window window = presentation.openWindow(url, channel);
            if (window instanceof StateRecoverable) {
                Class<? extends WindowState> stateClass = getStateClassByUseStateObject(TypeUtils.cast(window));
                WindowState windowState = gson.fromJson(stateObj, stateClass);
                ((StateRecoverable<?>) window).loadState(TypeUtils.cast(windowState));
            }
        }
        // 打开上次活跃的窗口
        JsonElement activeWindowObj = root.get(KEY_ACTIVE_WINDOW);
        if (activeWindowObj != null) {
            String activeUrl = activeWindowObj.getAsString();
            presentation.openWindow(activeUrl, Window.CHANNEL_DEFAULT);
        }
    }

    private static <T extends Window & StateRecoverable<?>>
    Class<? extends WindowState> getStateClassByUseStateObject(T window) {
        return window.getState().getClass();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Window & StateRecoverable<?>>
    Class<? extends WindowState> getStateClassByReflect(T window) {
        Class<?> windowClass = window.getClass();
        while (windowClass != null) {
            Type genericSuperclass = windowClass.getGenericSuperclass();
            if (genericSuperclass instanceof ParameterizedType) {
                ParameterizedType parameterizedType = ((ParameterizedType) genericSuperclass);
                Type rawType = parameterizedType.getRawType();
                Class<?> rawClass = (Class<?>) rawType;
                if (StateRecoverable.class.isAssignableFrom(rawClass)) {
                    Type type = parameterizedType.getActualTypeArguments()[0];
                    return (Class<? extends WindowState>) type;
                }
            }
            for (Type genericInterface : windowClass.getGenericInterfaces()) {
                if (genericInterface instanceof ParameterizedType) {
                    ParameterizedType parameterizedType = ((ParameterizedType) genericInterface);
                    Type rawType = parameterizedType.getRawType();
                    Class<?> rawClass = (Class<?>) rawType;
                    if (!StateRecoverable.class.isAssignableFrom(rawClass)) {
                        continue;
                    }
                    Type type = parameterizedType.getActualTypeArguments()[0];
                    return (Class<? extends WindowState>) type;
                }
            }
            windowClass = windowClass.getSuperclass();
        }
        return WindowState.class;
    }
}
