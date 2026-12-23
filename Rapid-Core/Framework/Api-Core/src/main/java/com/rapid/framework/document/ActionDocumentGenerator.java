package com.rapid.framework.document;

import com.rapid.framework.action.Action;
import com.rapid.framework.document.annotation.ClassDescription;

import java.util.ResourceBundle;

/**
 * 动作的文档生成器
 */
public class ActionDocumentGenerator extends ClassDocumentGenerator<Action> {
    @Override
    public String generateText(Class<? extends Action> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "动作名称" : "Action Name");
        String desc = (locale == Locale.CHINESE ? "动作描述" : "Description");
        String result = name + ": " + source.getSimpleName() +
                "\n" + desc + ": " + note;
        return result;
    }

    @Override
    public String generateMarkdown(Class<? extends Action> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "动作名称" : "Action Name");
        String desc = (locale == Locale.CHINESE ? "动作描述" : "Description");
        String result = "###" + name + "<br>" + source.getSimpleName() +
                "<br>###" + desc + "<br>" + note;
        return result;
    }

    @Override
    public String generateHtml(Class<? extends Action> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "动作名称" : "Action Name");
        String desc = (locale == Locale.CHINESE ? "动作描述" : "Description");
        String result = "<h3>" + name + "</h3><br>" + source.getSimpleName() +
                "<br><h3>" + desc + "</h3><br>" + note;
        return result;
    }
}
