package com.rapid.api.component.widget.editor;

import android.content.Context;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rapid.api.Platform;
import com.rapid.util.Pair;
import com.rapid.util.android.SAFUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.text.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class LocalEditorTheme implements EditorTheme {
    private File themeDir;
    private EditorAppearance appearance = new EditorAppearance(null, 1);
    private List<? extends ColorConfigGroup> configGroups;

    protected LocalEditorTheme(File themeDir) {
        this.themeDir = themeDir;
    }

    public LocalEditorTheme(String themeDirPath, List<? extends ColorConfigGroup> configGroups) throws IOException {
        this(new File(themeDirPath), configGroups);
    }

    public LocalEditorTheme(File themeDir, List<? extends ColorConfigGroup> configGroups) throws IOException {
        this.configGroups = configGroups;
        readTheme(themeDir);
    }

    @Override
    public String getName() {
        return themeDir.getName();
    }

    @Override
    public void loadAppearance(EditorAppearance appearance) throws Exception{
        this.appearance = appearance;
        if (appearance.fontPath != null) {
            File fontFile = new File(themeDir, appearance.getFontName());
            Context context = Platform.getApplicationContext();
            InputStream stream = SAFUtils.getInputForPath(context, appearance.fontPath);
            FileUtils.copyFile(stream, fontFile, true);
        }
    }

    @Override
    public EditorAppearance getAppearance() {
        return appearance;
    }

    @Override
    public void loadColorConfigs(List<? extends ColorConfigGroup> configGroups) {
        this.configGroups = configGroups;
    }

    @Override
    public Pair<ColorConfigGroup, ColorConfig> findParentColor(String parentGroupId, String parentKey) {
        for (ColorConfigGroup group : configGroups) {
            if (StringUtils.isEqual(group.getLanguageId(), parentGroupId)) {
                for (ColorConfig item : group.getConfigItems()) {
                    if (StringUtils.isEqual(item.key, parentKey)) {
                        return new Pair<>(group, item);
                    }
                }
            }
        }
        return null;
    }

    @Override
    public ColorConfigGroup findColorConfig(String id) {
        for (ColorConfigGroup group : configGroups) {
            if (StringUtils.isEqual(group.getLanguageId(), id)) {
                return group;
            }
        }
        return null;
    }

    @Override
    public List<? extends ColorConfigGroup> getColorConfigs() {
        return configGroups;
    }

    @Override
    public File getThemeDir() {
        return themeDir;
    }

    @Override
    public void save() throws IOException {
        writeTheme();
    }

    @Override
    public EditorTheme copy(File newThemeDir){
        LocalEditorTheme newTheme = new LocalEditorTheme(newThemeDir);
        return newTheme;
    }

    private void readTheme(File themeDir) throws IOException {
        this.themeDir = themeDir;
        String text = FileUtils.readFile(new File(themeDir, THEME_FILE_NAME));

        JsonObject root = JsonParser.parseString(text).getAsJsonObject();
        for (ColorConfigGroup colorConfigGroup : configGroups) {
            JsonElement element = root.get(colorConfigGroup.getLanguageId());
            if (element == null) {
                continue;
            }
            JsonObject configObj = element.getAsJsonObject();
            for (ColorConfig colorConfig : colorConfigGroup.getConfigItems()) {
                JsonElement colorEl = configObj.get(colorConfig.key);
                if (colorEl == null) {
                    continue;
                }
                colorConfig.color = colorEl.getAsInt();
            }
        }

        JsonElement fontEl = root.get(FONT_NAME);
        if (fontEl != null && !fontEl.isJsonNull()) {
            appearance.fontPath = themeDir + File.separator + fontEl.getAsString();
        }
        JsonElement lineSpacingEl = root.get(LINE_SPACING);
        if (lineSpacingEl != null && !lineSpacingEl.isJsonNull()) {
            appearance.lineSpacing = lineSpacingEl.getAsFloat();
        }
    }

    private void writeTheme() throws IOException {
        JsonObject root = new JsonObject();
        for (ColorConfigGroup group : configGroups) {
            JsonObject configObj = new JsonObject();
            for (ColorConfig item : group.getConfigItems()) {
                if (item.color == 0) {
                    continue;
                }
                configObj.addProperty(item.key, item.color);
            }
            root.add(group.getLanguageId(), configObj);
        }

        root.addProperty(FONT_NAME, appearance.getFontName());
        root.addProperty(LINE_SPACING, appearance.lineSpacing);

        File themeFile = new File(themeDir, THEME_FILE_NAME);
        FileUtils.writeFile(root.toString(), themeFile);
    }
}