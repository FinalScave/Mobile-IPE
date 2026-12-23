package com.rapid.framework.document;

import com.rapid.framework.document.annotation.ClassDescription;
import com.rapid.framework.document.annotation.ClassFunctionDescription;

import java.lang.reflect.Method;
import java.util.ResourceBundle;

/**
 * 其他类的文档生成器
 */
public class GeneralDocumentGenerator extends ClassDocumentGenerator<Object> {
    @Override
    public String generateText(Class<? extends Object> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String nameTitle = (locale == Locale.CHINESE ? "类名称" : "Class Name");
        String descTitle = (locale == Locale.CHINESE ? "类描述" : "Description");
        String result = nameTitle + ": " + source.getSimpleName() + "\n";
        result += descTitle + ": " + note + "\n";
        String members = "";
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
            members += event + "\n";
        }
        String methodEnum = (locale == Locale.CHINESE ? "具体方法" : "Methods");
        result += methodEnum + ": \n";
        result += members;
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
        String note = bundle.getString(annotation.key());
        String nameTitle = (locale == Locale.CHINESE ? "类名称" : "Class Name");
        String descTitle = (locale == Locale.CHINESE ? "类描述" : "Description");
        String result = "###" + nameTitle + "<br>" + source.getSimpleName() + "<br>";
        result += "###" + descTitle + "<br>" + note + "<br>";
        String members = "";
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
            members += event + "<br>";
        }
        String methodEnum = (locale == Locale.CHINESE ? "具体方法" : "Methods");
        result += "###" + methodEnum + "<br>";
        result += members;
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
        String note = bundle.getString(annotation.key());
        String nameTitle = (locale == Locale.CHINESE ? "类名称" : "Class Name");
        String descTitle = (locale == Locale.CHINESE ? "类描述" : "Description");
        String result = "<h3>" + nameTitle + "</h3>" + source.getSimpleName() + "<br>";
        result += "<h3>" + descTitle + "</h3>" + note + "<br>";
        String members = "";
        Method[] methods = source.getDeclaredMethods();
        for (int i = 0, methodsLength = methods.length; i < methodsLength; i++) {
            Method method = methods[i];
            ClassFunctionDescription function = method.getAnnotation(ClassFunctionDescription.class);
            if (function == null) {
                continue;
            }
            String methName = "<h4>" + (i + 1) + "." + method.getName() + "</h4>";
            String note2 = bundle.getString(function.key());
            String event = methName + note2;
            members += event + "<br>";
        }
        String methodEnum = (locale == Locale.CHINESE ? "具体方法" : "Methods");
        result += "<h3>" + methodEnum + "</h3>";
        result += members;
        return result;
    }
}
