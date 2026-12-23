package com.rapid.framework.document;

import com.rapid.framework.document.annotation.ClassDescription;
import com.rapid.framework.document.annotation.ClassFunctionDescription;
import com.rapid.framework.service.Service;

import java.lang.reflect.Method;
import java.util.ResourceBundle;

/**
 * 功能提供器的文档生成器
 */
public class ProviderDocumentGenerator extends ClassDocumentGenerator<Service> {
    @Override
    public String generateText(Class<? extends Service> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "功能提供器名称" : "Service Name");
        String desc = (locale == Locale.CHINESE ? "功能提供器描述" : "Description");
        String result = name + ": " + source.getSimpleName() +
                "\n" + desc + ": " + note;
        String events = "";
        Method[] methods = source.getDeclaredMethods();
        for (int i = 0, methodsLength = methods.length; i < methodsLength; i++) {
            Method method = methods[i];
            ClassFunctionDescription function = method.getAnnotation(ClassFunctionDescription.class);
            if (function == null) {
                continue;
            }
            String methName = (i + 1) + "." + method.getName() + "\n";
            String note2 = bundle.getString(function.key());
            String event = methName + note2;
            events += event + "\n";
        }
        String methodEnum = (locale == Locale.CHINESE ? "具体方法" : "Methods");
        result += "\n" + methodEnum + ": \n";
        result += events;
        return result;
    }

    @Override
    public String generateMarkdown(Class<? extends Service> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "功能提供器名称" : "Service Name");
        String desc = (locale == Locale.CHINESE ? "功能提供器描述" : "Description");
        String result = "###" + name + "<br>" + source.getSimpleName() +
                "<br>###" + desc + "<br>" + note;
        String events = "";
        Method[] methods = source.getDeclaredMethods();
        for (int i = 0, methodsLength = methods.length; i < methodsLength; i++) {
            Method method = methods[i];
            ClassFunctionDescription function = method.getAnnotation(ClassFunctionDescription.class);
            if (function == null) {
                continue;
            }
            String methName = "####" + (i + 1) + "." + method.getName() + "<br>";
            String note2 = bundle.getString(function.key());
            String event = methName + note2;
            events += event + "<br>";
        }
        String methodEnum = (locale == Locale.CHINESE ? "具体方法" : "Methods");
        result += "<br>" + methodEnum + "<br>";
        result += events;
        return result;
    }

    @Override
    public String generateHtml(Class<? extends Service> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "功能提供器名称" : "Service Name");
        String desc = (locale == Locale.CHINESE ? "功能提供器描述" : "Description");
        String result = "<h3>" + name + "<h3><br>" + source.getSimpleName() +
                "<br><h3>" + desc + "<h3><br>" + note;
        String events = "";
        Method[] methods = source.getDeclaredMethods();
        for (int i = 0, methodsLength = methods.length; i < methodsLength; i++) {
            Method method = methods[i];
            ClassFunctionDescription function = method.getAnnotation(ClassFunctionDescription.class);
            if (function == null) {
                continue;
        }
        String methName = "<h4>" + (i + 1) + "." + method.getName() + "<h4><br>";
        String note2 = bundle.getString(function.key());
            String event = methName + note2;
            events += event + "<br>";
        }
        String methodEnum = (locale == Locale.CHINESE ? "具体方法" : "Methods");
        result += "<br><h3>" + methodEnum + "<h3><br>";
        result += events;
        return result;
    }
}
