package com.rapid.framework.document;

import com.rapid.framework.document.annotation.ClassDescription;
import com.rapid.framework.document.annotation.ClassFunctionDescription;
import com.rapid.framework.event.Event;

import java.lang.reflect.Method;
import java.util.ResourceBundle;

/**
 * 事件的文档生成器
 */
public class EventDocumentGenerator extends ClassDocumentGenerator<Event> {
    @Override
    public String generateText(Class<? extends Event> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "事件名称" : "Event Name");
        String desc = (locale == Locale.CHINESE ? "事件描述" : "Description");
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
        String eventEnum = (locale == Locale.CHINESE ? "具体事件" : "Events");
        result += "\n" + eventEnum + ": \n";
        result += events;
        return result;
    }

    @Override
    public String generateMarkdown(Class<? extends Event> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "事件名称" : "Event Name");
        String desc = (locale == Locale.CHINESE ? "事件描述" : "Description");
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
        String eventEnum = (locale == Locale.CHINESE ? "具体事件" : "Events");
        result += "<br>" + eventEnum + "<br>";
        result += events;
        return result;
    }

    @Override
    public String generateHtml(Class<? extends Event> source, Locale locale) {
        ClassDescription annotation = source.getAnnotation(ClassDescription.class);
        if (annotation == null) {
            return null;
        }
        ResourceBundle bundle = ResourceBundle.getBundle(annotation.bundle(),
                java.util.Locale.getDefault(), source.getClassLoader());
        String note = bundle.getString(annotation.key());
        String name = (locale == Locale.CHINESE ? "事件名称" : "Event Name");
        String desc = (locale == Locale.CHINESE ? "事件描述" : "Description");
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
        String eventEnum = (locale == Locale.CHINESE ? "具体事件" : "Events");
        result += "<br><h3>" + eventEnum + "<h3><br>";
        result += events;
        return result;
    }
}
