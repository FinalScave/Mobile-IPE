package cn.tiecode.android.project.model;

import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.template.TieAppTemplate;
import cn.tiecode.compiler.foundation.TCSourceVersion;

public class ConfigModel {
    public final static String APP_NAME = TieAppTemplate.KEY_APP_NAME;
    public final static String PACKAGE = TieAppTemplate.KEY_APP_PKG;
    public final static String PACKAGE_OLD = "package";
    public final static String MIN_SDK = "min_sdk";
    public final static String TARGET_SDK = "target_sdk";
    public final static String VERSION_CODE = "version_code";
    public final static String VERSION_NAME = "version_name";
    public final static String ICON_PATH = "icon_path";
    public final static String SOURCE_VERSION = TieAppTemplate.KEY_SOURCE_VERSION;
    public final static String MACRO_DEFINITIONS = "macro_definitions";

    private JSONObject root;
    public String appName;
    public String pkgName;
    public int minSdk = 21;
    public int targetSdk = 26;
    public int versionCode = 1;
    public String versionName = "1.0";
    public String iconPath;
    public String macroDefinitions = "";
    public int projectVersion = TiecodeAppProject.VERSION_1;
    public int sourceVersion = TCSourceVersion.VERSION_4_6.getValue();

    public void readJSONText(String text) throws JSONException {
        this.root = new JSONObject(text);
        readJSON();
    }

    private void readJSON() {
        appName = root.optString(APP_NAME, "我的应用");
        if (root.has(PACKAGE_OLD)){
            pkgName = root.optString(PACKAGE_OLD,"cn.tiecode.app");
        } else {
            pkgName = root.optString(PACKAGE, "cn.tiecode.app");
        }
        minSdk = root.optInt(MIN_SDK, 21);
        targetSdk = root.optInt(TARGET_SDK, 28);
        versionCode = root.optInt(VERSION_CODE, 1);
        versionName = root.optString(VERSION_NAME, "1.0");
        iconPath = root.optString(ICON_PATH, null);
        macroDefinitions = root.optString(MACRO_DEFINITIONS, "");
        projectVersion = root.optInt(TieAppTemplate.KEY_PROJECT_VERSION, TiecodeAppProject.VERSION_1);
        sourceVersion = root.optInt(SOURCE_VERSION, TCSourceVersion.VERSION_4_6.getValue());
    }

    public void writeJSON(File file) throws JSONException, IOException {
        root.put(APP_NAME, appName);
        if (root.has(PACKAGE_OLD)){
            root.remove(PACKAGE_OLD);
        }
        root.put(PACKAGE, pkgName);
        root.put(MIN_SDK, minSdk);
        root.put(TARGET_SDK, targetSdk);
        root.put(VERSION_CODE, versionCode);
        root.put(VERSION_NAME, versionName);
        root.put(ICON_PATH, iconPath);
        root.put(SOURCE_VERSION, sourceVersion);
        root.put(MACRO_DEFINITIONS, macroDefinitions == null ? "" : macroDefinitions);
        FileUtils.writeFile(root.toString(4), file);
    }
}
