package com.rapid.android.ui.widget.editor.sweetline;

import android.content.res.AssetManager;
import android.util.Log;

import com.qiplat.sweetline.HighlightConfig;
import com.qiplat.sweetline.HighlightEngine;
import com.qiplat.sweetline.SyntaxCompileError;
import com.qiplat.sweetline.SyntaxRule;
import com.qiplat.sweetline.TextAnalyzer;
import com.rapid.api.Platform;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.HighlightToken;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SweetLineEngine {
    private static final String TAG = "SweetLineEngine";
    private static final String ASSET_DIR = "sweetline";

    private static HighlightEngine engine;
    private static boolean initialized;
    private static boolean compiled;
    private static boolean failed;
    private static final Set<String> compiledSyntaxNames = new HashSet<>();
    private static final Map<String, Integer> registeredStyleIds = new HashMap<>();
    private static final Map<Integer, SweetLineConfigItem> styleConfigs = new HashMap<>();

    private SweetLineEngine() {
    }

    static synchronized TextAnalyzer createAnalyzer(String syntaxName) {
        if (failed) {
            return null;
        }
        try {
            ensureInitialized();
            ensureCompiled();
            if (!compiledSyntaxNames.contains(syntaxName)) {
                Log.w(TAG, "SweetLine syntax not found: " + syntaxName);
                return null;
            }
            return engine.createAnalyzerBySyntaxName(syntaxName);
        } catch (Exception e) {
            failed = true;
            Log.w(TAG, "Failed to initialize SweetLine", e);
            return null;
        }
    }

    private static void ensureInitialized() {
        if (initialized) {
            return;
        }
        HighlightConfig config = new HighlightConfig(false, false, 4);
        engine = new HighlightEngine(config);
        configureStyles(engine);
        engine.defineMacro("ANDROID");
        initialized = true;
    }

    private static void ensureCompiled() throws Exception {
        if (compiled) {
            return;
        }
        AssetManager assets = Platform.getApplicationContext().getAssets();
        String[] fileNames = assets.list(ASSET_DIR);
        if (fileNames == null || fileNames.length == 0) {
            throw new IllegalStateException("No SweetLine syntax assets found");
        }
        Arrays.sort(fileNames);
        List<String> pending = new ArrayList<>();
        for (String fileName : fileNames) {
            if (fileName.endsWith(".json")) {
                pending.add(fileName);
            }
        }
        SyntaxCompileError lastCompileError = null;
        while (!pending.isEmpty()) {
            int before = pending.size();
            Iterator<String> iterator = pending.iterator();
            while (iterator.hasNext()) {
                String fileName = iterator.next();
                try {
                    SyntaxRule rule = engine.compileSyntaxFromJson(readAsset(assets, ASSET_DIR + "/" + fileName));
                    if (rule != null) {
                        compiledSyntaxNames.add(rule.getName());
                    }
                    iterator.remove();
                } catch (SyntaxCompileError e) {
                    lastCompileError = e;
                }
            }
            if (pending.size() == before) {
                if (lastCompileError != null) {
                    throw lastCompileError;
                }
                throw new IllegalStateException("Unresolved SweetLine syntax dependencies: " + pending);
            }
        }
        compiled = true;
    }

    private static String readAsset(AssetManager assets, String path) throws Exception {
        try (InputStream input = assets.open(path);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }

    static SweetLineConfigItem getStyleConfig(int styleId) {
        return styleConfigs.get(styleId);
    }

    private static void configureStyles(HighlightEngine engine) {
        registerBuiltInStyle(engine, "keyword", HighlightToken.KEYWORD);
        registerBuiltInStyle(engine, "string", HighlightToken.STRING);
        registerBuiltInStyle(engine, "number", HighlightToken.LITERAL);
        registerBuiltInStyle(engine, "comment", HighlightToken.COMMENT);
        registerBuiltInStyle(engine, "class", HighlightToken.CLASS);
        registerBuiltInStyle(engine, "method", HighlightToken.FUNCTION);
        registerBuiltInStyle(engine, "variable", HighlightToken.VARIABLE);
        registerBuiltInStyle(engine, "punctuation", HighlightToken.OPERATOR);
        registerBuiltInStyle(engine, "annotation", HighlightToken.FUNCTION);
        registerBuiltInStyle(engine, "preprocessor", HighlightToken.KEYWORD);
        registerBuiltInStyle(engine, "macro", HighlightToken.KEYWORD);
        registerBuiltInStyle(engine, "lifetime", HighlightToken.CLASS);
        registerBuiltInStyle(engine, "selector", HighlightToken.CLASS);
        registerBuiltInStyle(engine, "builtin", HighlightToken.KEYWORD);
        registerBuiltInStyle(engine, "url", HighlightToken.STRING);
        registerBuiltInStyle(engine, "property", HighlightToken.VARIABLE);
        configureThemeStyles(engine);
    }

    private static void configureThemeStyles(HighlightEngine engine) {
        try {
            EditorThemeService themeService = Platform.getService(DomainServiceKeys.EDITOR_THEME);
            if (themeService == null) {
                return;
            }
            for (ColorConfigGroup colorConfigGroup : themeService.getColorConfigGroups()) {
                if (!(colorConfigGroup instanceof SweetLineColorConfigGroup)) {
                    continue;
                }
                Map<String, SweetLineConfigItem> mapping =
                        ((SweetLineColorConfigGroup) colorConfigGroup).getSweetLineConfigMapping();
                if (mapping == null || mapping.isEmpty()) {
                    continue;
                }
                for (ColorConfig colorConfig : colorConfigGroup.getConfigItems()) {
                    SweetLineConfigItem configItem = mapping.get(colorConfig.key);
                    if (configItem == null || configItem.styleNames == null) {
                        continue;
                    }
                    for (String styleName : configItem.styleNames) {
                        registerThemeStyle(engine, styleName, colorConfig.highlightToken, configItem);
                    }
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to register SweetLine theme styles", e);
        }
    }

    private static void registerBuiltInStyle(HighlightEngine engine, String styleName, int styleId) {
        engine.registerStyleName(styleName, styleId);
        registeredStyleIds.put(styleName, styleId);
    }

    private static void registerThemeStyle(
            HighlightEngine engine,
            String styleName,
            int styleId,
            SweetLineConfigItem configItem
    ) {
        if (styleName == null || styleName.isEmpty()) {
            return;
        }
        Integer existingStyleId = registeredStyleIds.get(styleName);
        if (existingStyleId != null) {
            if (existingStyleId != styleId) {
                Log.w(TAG, "Ignored duplicate SweetLine style: " + styleName);
            }
            return;
        }
        engine.registerStyleName(styleName, styleId);
        registeredStyleIds.put(styleName, styleId);
        styleConfigs.put(styleId, configItem);
    }
}
