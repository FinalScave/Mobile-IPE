package com.rapid.framework.document;

import com.rapid.framework.document.annotation.ClassDescription;
import com.rapid.framework.document.annotation.ClassKeyDescription;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ResourceBundle;

/**
 * 数据的文档生成器
 */
public class DataDocumentGenerator extends ClassDocumentGenerator<Object> {
    @Override
    public String generateText(Class<? extends Object> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        Field[] fields = source.getDeclaredFields();
        String unitTitle = (locale == Locale.CHINESE ? "数据单元" : "Data Unit");
        String typeTitle = (locale == Locale.CHINESE ? "数据类型" : "Data Type");
        String nameTitle = (locale == Locale.CHINESE ? "数据名称" : "Data Name");
        String descTitle = (locale == Locale.CHINESE ? "数据描述" : "Description");
        String className = source.getSimpleName();
        String unit = className.substring(0, className.length() - 4);
        String result = unitTitle + ": " + unit + "\n";
        for (Field field : fields) {
            ClassKeyDescription keyDescription = field.getAnnotation(ClassKeyDescription.class);
            if (keyDescription == null) {
                continue;
            }
            String note = bundle.getString(keyDescription.key());
            ParameterizedType genericType = (ParameterizedType) field.getGenericType();
            Class<?> typeClass = (Class<?>) genericType.getActualTypeArguments()[0];
            String type = typeClass.getSimpleName();
            result += typeTitle + ": " + type + "\n";
            result += nameTitle + ": " + field.getName() + "\n";
            result += descTitle + ": " + note + "\n";
        }
        return result;
    }

    @Override
    public String generateMarkdown(Class<? extends Object> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        Field[] fields = source.getDeclaredFields();
        String unitTitle = (locale == Locale.CHINESE ? "数据单元" : "Data Unit");
        String typeTitle = (locale == Locale.CHINESE ? "数据类型" : "Data Type");
        String nameTitle = (locale == Locale.CHINESE ? "数据名称" : "Data Name");
        String descTitle = (locale == Locale.CHINESE ? "数据描述" : "Description");
        String className = source.getSimpleName();
        String unit = className.substring(0, className.length() - 4);
        String result = "###" + unitTitle + "<br>" + unit + "<br>";
        for (Field field : fields) {
            ClassKeyDescription keyDescription = field.getAnnotation(ClassKeyDescription.class);
            if (keyDescription == null) {
                continue;
            }
            String note = bundle.getString(keyDescription.key());
            ParameterizedType genericType = (ParameterizedType) field.getGenericType();
            Class<?> typeClass = (Class<?>) genericType.getActualTypeArguments()[0];
            String type = typeClass.getSimpleName();
            result += "####" + typeTitle + "<br>" + type + "<br>";
            result += "####" + nameTitle + "<br>" + field.getName() + "<br>";
            result += "####" + descTitle + "<br>" + note + "<br>";
        }
        return result;
    }

    @Override
    public String generateHtml(Class<? extends Object> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        Field[] fields = source.getDeclaredFields();
        String unitTitle = (locale == Locale.CHINESE ? "数据单元" : "Data Unit");
        String typeTitle = (locale == Locale.CHINESE ? "数据类型" : "Data Type");
        String nameTitle = (locale == Locale.CHINESE ? "数据名称" : "Data Name");
        String descTitle = (locale == Locale.CHINESE ? "数据描述" : "Description");
        String className = source.getSimpleName();
        String unit = className.substring(0, className.length() - 4);
        String result = "<h3>" + unitTitle + "</h3><br>" + unit + "<br>";
        for (Field field : fields) {
            ClassKeyDescription keyDescription = field.getAnnotation(ClassKeyDescription.class);
            if (keyDescription == null) {
                continue;
            }
            String note = bundle.getString(keyDescription.key());
            ParameterizedType genericType = (ParameterizedType) field.getGenericType();
            Class<?> typeClass = (Class<?>) genericType.getActualTypeArguments()[0];
            String type = typeClass.getSimpleName();
            result += "<h4>" + typeTitle + "</h4><br>" + type + "<br>";
            result += "<h4>" + nameTitle + "</h4><br>" + field.getName() + "<br>";
            result += "<h4>" + descTitle + "</h4><br>" + note + "<br>";
        }
        return result;
    }
}
