package com.rapid.framework.extension.document;

import android.util.ArrayMap;

import com.rapid.framework.document.Locale;
import com.rapid.framework.document.ObjectDocumentGenerator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.ExtensionManager;
import com.rapid.framework.extension.point.ExtensionPoint;

import java.util.Map;
import java.util.ResourceBundle;

/**
 * 扩展点的文档生成器
 */
public class ExtensionPointDocumentGenerator extends ObjectDocumentGenerator<ExtensionManager> {
    private static Map<String, ResourceBundle> bundleMap = new ArrayMap<>();

    @Override
    public String generateText(ExtensionManager source, Locale locale) {
        Iterable<ExtensionPoint> extensionPoints = source.getExtensionPoints();
        String result = "";
        int order = 1;
        for (ExtensionPoint extensionPoint : extensionPoints) {
            Class<? extends ExtensionPoint> pointClass = extensionPoint.getClass();
            PointDescription pointDescription = pointClass.getAnnotation(PointDescription.class);
            if (pointDescription != null) {
                String bundleName = pointDescription.bundle();
                ResourceBundle bundle = bundleMap.get(bundleName);
                if (bundle == null) {
                    bundle = ResourceBundle.getBundle(
                            bundleName,
                            java.util.Locale.getDefault(),
                            pointClass.getClassLoader()
                    );
                    bundleMap.put(bundleName, bundle);
                }
                String note = bundle.getString(pointDescription.key());
                String name = (locale == Locale.CHINESE ? "扩展点名称" : "Point Name");
                String desc = (locale == Locale.CHINESE ? "扩展点描述" : "Description");
                String config = (locale == Locale.CHINESE ? "扩展点配置" : "Configs");
                String pointName = extensionPoint.getName();
                result += order + " " + pointName + "\n";
                result += name + ": " + pointName + "\n";
                result += desc + ": " + note + "\n";
                result += config + ": \n";
                PointConfigDescription[] configDescriptions = pointDescription.configs();
                for (PointConfigDescription configDescription : configDescriptions) {
                    String configName = configDescription.name();
                    String configDesc = bundle.getString(configDescription.key());
                    result += "    " +  configName + ": " + configDesc + "\n";
                }
                if (pointDescription.scoped()) {
                    result += "    scope: 指定该扩展点实现生效的作用域\n";
                    result += "        unit: 指定作用域单元，目前仅支持 global 和 project \n";
                    result += "        identifier/identifiers: 指定作用域单元标识符，比如工程类型标识符 std.android\n";
                }
                result += "\n";
            }
            order++;
        }
        return result;
    }

    @Override
    public String generateMarkdown(ExtensionManager source, Locale locale) {
        Iterable<ExtensionPoint> extensionPoints = source.getExtensionPoints();
        String result = "";
        int order = 1;
        for (ExtensionPoint extensionPoint : extensionPoints) {
            Class<? extends ExtensionPoint> pointClass = extensionPoint.getClass();
            PointDescription pointDescription = pointClass.getAnnotation(PointDescription.class);
            if (pointDescription != null) {
                String bundleName = pointDescription.bundle();
                ResourceBundle bundle = bundleMap.get(bundleName);
                if (bundle == null) {
                    bundle = ResourceBundle.getBundle(
                            bundleName,
                            java.util.Locale.getDefault(),
                            pointClass.getClassLoader()
                    );
                    bundleMap.put(bundleName, bundle);
                }
                String note = bundle.getString(pointDescription.key());
                String name = (locale == Locale.CHINESE ? "扩展点名称" : "Point Name");
                String desc = (locale == Locale.CHINESE ? "扩展点描述" : "Description");
                String config = (locale == Locale.CHINESE ? "扩展点配置" : "Configs");
                String pointName = extensionPoint.getName();
                result += "## " + pointName + "\n";
                result += name + ": " + pointName + "<br>\n";
                result += desc + ": " + note + "<br>\n";
                result += config + ":<br>\n";
                PointConfigDescription[] configDescriptions = pointDescription.configs();
                for (int i = 0; i < configDescriptions.length; i++) {
                    PointConfigDescription configDescription = configDescriptions[i];
                    String configName = configDescription.name();
                    String configDesc = bundle.getString(configDescription.key());
                    result += " - " + configName + ": " + configDesc;
                    if (i == configDescriptions.length - 1 && !pointDescription.scoped()) {
                        result += "\n";
                    } else {
                        result += " \n";
                    }
                }
                if (pointDescription.scoped()) {
                    result += " - scope: 指定该扩展点实现生效的作用域 \n";
                    result += "     - unit: 指定作用域单元，目前仅支持 global 和 project \n";
                    result += "     - identifier/identifiers: 指定作用域单元标识符，比如工程类型标识符 std.android \n";
                }
                result += "\n";
            }
            order++;
        }
        return result;
    }

    @Override
    public String generateHtml(ExtensionManager source, Locale locale) {
        Iterable<ExtensionPoint> extensionPoints = source.getExtensionPoints();
        String result = "";
        int order = 1;
        for (ExtensionPoint extensionPoint : extensionPoints) {
            Class<? extends ExtensionPoint> pointClass = extensionPoint.getClass();
            PointDescription pointDescription = pointClass.getAnnotation(PointDescription.class);
            if (pointDescription != null) {
                String bundleName = pointDescription.bundle();
                ResourceBundle bundle = bundleMap.get(bundleName);
                if (bundle == null) {
                    bundle = ResourceBundle.getBundle(
                            bundleName,
                            java.util.Locale.getDefault(),
                            pointClass.getClassLoader()
                    );
                    bundleMap.put(bundleName, bundle);
                }
                String note = bundle.getString(pointDescription.key());
                String name = (locale == Locale.CHINESE ? "扩展点名称" : "Point Name");
                String desc = (locale == Locale.CHINESE ? "扩展点描述" : "Description");
                String config = (locale == Locale.CHINESE ? "扩展点配置" : "Configs");
                String pointName = extensionPoint.getName();
                result += "<h4>" + order + " " + pointName + "</h4>";
                result += name + ": " + pointName + "<br>";
                result += desc + ": " + note + "<br>";
                result += config + ": <br>";
                PointConfigDescription[] configDescriptions = pointDescription.configs();
                for (PointConfigDescription configDescription : configDescriptions) {
                    String configName = configDescription.name();
                    String configDesc = bundle.getString(configDescription.key());
                    result += "    " +  configName + ": " + configDesc + "<br>";
                }
                if (pointDescription.scoped()) {
                    result += "    scope: 指定该扩展点实现生效的作用域<br>";
                    result += "        unit: 指定作用域单元，目前仅支持 global 和 project <br>";
                    result += "        identifier/identifiers: 指定作用域单元标识符，比如工程类型标识符 std.android<br>";
                }
                result += "<br>";
            }
            order++;
        }
        return result;
    }
}
