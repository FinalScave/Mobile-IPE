package com.qiplat.develop;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.ArrayMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rapid.api.Platform;
import com.rapid.api.Unit;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.api.framework.domain.menu.DomainMenuAction;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.program.ProgramInstaller;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.program.impl.manager.ProgramManagerImpl;
import com.rapid.program.impl.util.ProgramInstallerImpl;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import studio.apksupport.install.ApkInstallOpeningOption;
import studio.apksupport.view.ApkViewOpeningOption;
import studio.apksupport.view.ApkViewerWindow;
import studio.apksupport.view.ApkViewerWindowFactory;
import studio.basic.lang.csml.CsmlLanguageFactory;
import studio.basic.lang.gitignore.GitignoreLanguageFactory;
import studio.basic.lang.json.JSONLanguageFactory;
import studio.basic.lang.markdown.MarkdownLanguage;
import studio.basic.lang.markdown.MarkdownLanguageFactory;
import studio.basic.lang.markdown.MarkdownOperatorProvider;
import studio.basic.lang.markdown.color.MdColorConfigGroup;
import studio.basic.lang.properties.PropertiesLanguageFactory;
import studio.basic.lang.xml.XmlLanguage;
import studio.basic.lang.xml.XmlLanguageEngine;
import studio.basic.lang.xml.XmlLanguageFactory;
import studio.basic.lang.xml.XmlOperatorProvider;
import studio.git.CloneGitProjectCreationOption;
import studio.git.GitMenuAction;
import studio.git.GitToolPageFactory;
import studio.markdown.MarkdownOpeningOption;
import studio.markdown.MarkdownWindow;
import studio.markdown.MarkdownWindowFactory;
import studio.mediaview.music.MusicOpeningOption;
import studio.mediaview.music.MusicWindow;
import studio.mediaview.music.MusicWindowFactory;
import studio.mediaview.photo.PhotoOpeningOption;
import studio.mediaview.photo.PhotoWindow;
import studio.mediaview.photo.PhotoWindowFactory;

public final class DefaultPlugins {
    private final static List<String> INTERNAL_PLUGINS = Arrays.asList(
            "studio.java.compiler8", "com.tiecode.pastejava", "rmx.kkaheng.maven"
    );

    private final static List<String> TIECODE_PLUGINS = Arrays.asList(
            "com.tiecode.pastejava", "rmx.kkaheng.maven"
    );

    private final static String PLUGIN_VERSION_FILE = "plugins.json";

    public static File getInternalPluginDir(Context context) {
        return new File(context.getExternalFilesDir(null), "plugins");
    }

    public static boolean isInternalPlugin(String id) {
        return INTERNAL_PLUGINS.contains(id);
    }

    public static void installInternalPlugins(Context context) {
        boolean hasNewPlugins = false;
        File pluginDir = getInternalPluginDir(context);
        if (!pluginDir.exists()) {
            pluginDir.mkdir();
        }
        InternalPluginInfo localVersions = collectLocalPluginVersions(pluginDir);
        try {
            String text = AssetUtils.readAsset(context, "plugins/" + PLUGIN_VERSION_FILE);
            JsonObject root = JsonParser.parseString(text).getAsJsonObject();
            JsonArray elements = root.get("elements").getAsJsonArray();
            if (root.has("date") && root.get("date").getAsInt() > localVersions.date) {
                FileUtils.deleteChildren(pluginDir);
            }
            for (int i = 0; i < elements.size(); i++) {
                JsonObject pluginObj = elements.get(i).getAsJsonObject();
                String id = pluginObj.get("id").getAsString();
                if (!AppConfig.isTiecode() && TIECODE_PLUGINS.contains(id)) {
                    // 非结绳环境下，不安装结绳插件
                    continue;
                }
                String name = pluginObj.get("name").getAsString();
                if (new File(pluginDir, id).exists()) {
                    int version = pluginObj.get("version").getAsInt();
                    int localVersion = 0;
                    if (localVersions.versionMap.containsKey(id)) {
                        localVersion = localVersions.versionMap.get(id);
                    }
                    if (version > localVersion) {
                        installInternalPlugin(context, "plugins/" + name);
                        hasNewPlugins = true;
                    }
                } else {
                    installInternalPlugin(context, "plugins/" + name);
                    hasNewPlugins = true;
                }
            }
            if (hasNewPlugins) {
                AssetUtils.copyAsset(context, "plugins/" + PLUGIN_VERSION_FILE,
                        new File(pluginDir, PLUGIN_VERSION_FILE));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void assemble() {
        ContextFramework framework = Platform.getFramework();
        // 系统Log查看器
        DomainMenuService domainMenuService = framework.getService(ServiceKeys.MENU);
        // markdown+媒体预览
        ProjectFileExtender fileExtender = framework.getService(ProjectServiceKeys.FILE_EXTENSION);
        fileExtender.addPSObjectOpeningOption(
                new MarkdownOpeningOption(), ".md");
        fileExtender.addPSObjectOpeningOption(
                new PhotoOpeningOption(), ".png", ".jpg", ".jpeg", ".bmp");
        fileExtender.addPSObjectOpeningOption(
                new MusicOpeningOption(), ".mp3", ".aac", ".flac", ".mid", ".ogg");
        WindowService windowService = framework.getService(ServiceKeys.WINDOW);
        windowService.registerWindowFactory(MarkdownWindow.CHANNEL_MARKDOWN, new MarkdownWindowFactory());
        windowService.registerWindowFactory(PhotoWindow.CHANNEL_PHOTO, new PhotoWindowFactory());
        windowService.registerWindowFactory(MusicWindow.CHANNEL_MUSIC, new MusicWindowFactory());
        // 基础语言
        LanguageManager languageManager = framework.getService(ProjectServiceKeys.LANGUAGE);
        languageManager.registerLanguageFactory(new XmlLanguageFactory());
        languageManager.registerEngine(XmlLanguage.ID, new XmlLanguageEngine());
        languageManager.registerOperatorProvider(XmlLanguage.ID, new XmlOperatorProvider());
        languageManager.registerLanguageFactory(new JSONLanguageFactory());
        languageManager.registerLanguageFactory(new CsmlLanguageFactory());
        languageManager.registerLanguageFactory(new GitignoreLanguageFactory());
        languageManager.registerLanguageFactory(new PropertiesLanguageFactory());
        languageManager.registerLanguageFactory(new MarkdownLanguageFactory());
        languageManager.registerOperatorProvider(MarkdownLanguage.ID, new MarkdownOperatorProvider());
        EditorThemeService themeService = framework.getService(DomainServiceKeys.EDITOR_THEME);
        themeService.addColorConfigGroup(new MdColorConfigGroup());
        // Git
        DomainPageService pageService = framework.getService(DomainServiceKeys.PAGE);
        pageService.registerToolPageFactory(new GitToolPageFactory());
        domainMenuService.registerMenuActionAfter(new GitMenuAction(), DomainMenuAction.ID_BUILD_LOG);
        ProjectFramework projectFramework = framework.getFramework(Unit.Keys.PROJECT);
        projectFramework.addProjectCreationOption(new CloneGitProjectCreationOption());
        // Apk支持
        fileExtender.addPSObjectOpeningOption(new ApkInstallOpeningOption(), ".apk", ".apk.1");
        fileExtender.addPSObjectOpeningOption(new ApkViewOpeningOption(), ".apk", ".apk.1");
        windowService.registerWindowFactory(ApkViewerWindow.CHANNEL_APK_VIEW, new ApkViewerWindowFactory());

        //framework.addEvent(ProjectEventKeys.LIFECYCLE, Assembly.newObject(TutorialProjectEvent.class));
    }

    private static void installInternalPlugin(Context context, String assetName) {
        String pluginDir = getInternalPluginDir(context).getPath();
        ProgramInstaller installer = new ProgramInstallerImpl(ProgramManagerImpl.getInstance(), pluginDir);
        installer.installFromAsset(context, assetName, new ProgramInstaller.InstallProgramCallback() {
            @Override
            public void onSuccess(@NonNull ProgramWrapper<?, ?, ?> wrapper, boolean needReboot) {

            }

            @Override
            public void onFailure(@Nullable String msg) {

            }
        });
    }

    private static InternalPluginInfo collectLocalPluginVersions(File pluginDir) {
        Map<String, Integer> map = new ArrayMap<>();
        int date = 0;
        File file = new File(pluginDir, PLUGIN_VERSION_FILE);
        if (file.exists()) {
            try {
                String text = FileUtils.readFile(file);
                JsonObject root = JsonParser.parseString(text).getAsJsonObject();
                JsonArray elements = root.get("elements").getAsJsonArray();
                for (int i = 0; i < elements.size(); i++) {
                    JsonObject pluginObj = elements.get(i).getAsJsonObject();
                    String id = pluginObj.get("id").getAsString();
                    int version = pluginObj.get("version").getAsInt();
                    map.put(id, version);
                }
                if (root.has("date")) {
                    date = root.get("date").getAsInt();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return new InternalPluginInfo(date, map);
    }

    private static class InternalPluginInfo {
        int date;
        Map<String, Integer> versionMap;

        public InternalPluginInfo(int date, Map<String, Integer> versionMap) {
            this.date = date;
            this.versionMap = versionMap;
        }
    }
}
