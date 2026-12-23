package com.qiplat.develop.framework.project.component;

import android.util.ArrayMap;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.component.Component;
import com.rapid.api.project.component.PersistenceConfig;
import com.rapid.api.project.component.StatePersistent;
import com.rapid.api.project.component.running.RunManager;
import com.rapid.framework.annotation.Desc;
import com.rapid.util.Pair;
import com.rapid.util.TypeUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import studio.git.model.GitConfig;

public final class ProjectComponentUtil {
    private final static String DEFAULT_EXTENSION = ".json";

    public static void injectPlatformComponents(Project project) {
        // 虽然在CodeProject基类注册了RunManager，但防止插件开发者不继承CodeProject，这里再判断一下
        if (!project.hasComponent(RunManager.class)) {
            project.addComponent(new RunManager());
        }
        project.addComponent(new ProjectStructureState());
        project.addComponent(new GitConfig());
        // 插件注册的components
        Platform.getService(ProjectServiceKeys.COMPONENT).injectToProject(project);
    }

    public static void persistComponents(Project project) {
        Gson gson = new Gson();
        Map<@Desc("FileName") String, List<Pair<@Desc("ComponentName") String, JsonObject>>> map
                = new ArrayMap<>();
        Iterable<Component> components = project.getComponents();
        for (Component component : components) {
            if (component instanceof StatePersistent) {
                PersistenceConfig config = ((StatePersistent<?>) component).getPersistenceConfig();
                if (config == null) {
                    continue;
                }

                Object state = ((StatePersistent<?>) component).getState();
                JsonObject stateJson = gson.toJsonTree(state).getAsJsonObject();
                String filename = normalizeFileName(config.file);
                List<Pair<@Desc("ComponentName") String, JsonObject>> pairs = map.get(filename);
                if (pairs == null) {
                    pairs = new ArrayList<>();
                    map.put(filename, pairs);
                }

                String componentName = getComponentName(component, config);
                pairs.add(new Pair<>(componentName, stateJson));
            }
        }

        for (Map.Entry<@Desc("FileName") String,
                List<Pair<@Desc("ComponentName") String, JsonObject>>> entry : map.entrySet()) {
            String filename = entry.getKey();
            JsonObject root = new JsonObject();
            for (Pair<String, JsonObject> pair : entry.getValue()) {
                root.add(pair.key, pair.value);
            }
            try {
                File dataFile = getStorageFile(project, filename);
                FileUtils.writeFile(root.toString(), dataFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void loadComponents(Project project) {
        Gson gson = new Gson();
        Map<@Desc("FileName") String, JsonObject> map = new ArrayMap<>();
        Iterable<Component> components = project.getComponents();
        for (Component component : components) {
            if (component instanceof StatePersistent) {
                PersistenceConfig config = ((StatePersistent<?>) component).getPersistenceConfig();
                if (config == null) {
                    continue;
                }

                String filename = normalizeFileName(config.file);
                JsonObject fileRoot = map.get(filename);
                if (fileRoot == null) {
                    try {
                        File dataFile = getStorageFile(project, filename);
                        if (dataFile.exists()) {
                            String text = FileUtils.readFile(dataFile);
                            fileRoot = JsonParser.parseString(text).getAsJsonObject();
                            map.put(filename, fileRoot);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                if (fileRoot == null) {
                    continue;
                }

                String componentName = getComponentName(component, config);
                JsonElement element = fileRoot.get(componentName);
                if (element == null) {
                    continue;
                }
                JsonObject stateJson = element.getAsJsonObject();
                Object state = gson.fromJson(stateJson, ((StatePersistent<?>) component).getState().getClass());
                ((StatePersistent<?>) component).loadState(TypeUtils.cast(state));
            }
        }
    }

    public static void didOpenProject(Project project) {
        Iterable<Component> components = project.getComponents();
        for (Component component : components) {
            component.didOpenProject(project);
        }
    }

    public static void didCloseProject(Project project) {
        Iterable<Component> components = project.getComponents();
        for (Component component : components) {
            component.didCloseProject(project);
        }
    }

    private static String normalizeFileName(String filename) {
        filename = filename.toLowerCase();
        if (filename.indexOf('.') == -1) {
            filename += DEFAULT_EXTENSION;
        }
        return filename;
    }

    private static String getComponentName(Component component, PersistenceConfig config) {
        String componentName = config.tag;
        if (componentName == null) {
            componentName = component.getName();
        }
        return componentName;
    }

    private static File getStorageFile(Project project, String filename) throws IOException {
        return project.getChildFile(
                Project.DIR_CACHE + File.separator + filename);
    }
}
