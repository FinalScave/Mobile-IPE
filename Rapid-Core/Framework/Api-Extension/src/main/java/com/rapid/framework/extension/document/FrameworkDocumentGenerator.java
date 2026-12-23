package com.rapid.framework.extension.document;

/**
 * 框架文档生成器
 */
public class FrameworkDocumentGenerator {
/*
    public static void generateDocument(Locale locale) {
        String introTitle = (locale == Locale.CHINESE ? "介绍" : "Introduction");
        StringBuilder builder = new StringBuilder();
        builder.append("Service ").append(introTitle).append("\n");
        builder.append(generateProviderDocument(locale));
        builder.append("Event ").append(introTitle).append("\n");
        builder.append(generateEventDocument(locale));
        builder.append("Data ").append(introTitle).append("\n");
        builder.append(generateDataDocument(locale));
        builder.append("Action ").append(introTitle).append("\n");
        builder.append(generateActionDocument(locale));
        builder.append("General Class ").append(introTitle).append("\n");
        builder.append(generateGeneralDocument(locale));
        String result = builder.toString();
        System.out.println(result);
    }

    public static String generateGeneralDocument(Locale locale) {
        Class<?>[] generalClasses = {
                Plugin.class, PluginDescriptor.class, ProgramManager.class, PluginWrapper.class,
                PluginModel.class, PluginForm.class, Logger.class,
                Project.class, ProjectManager.class, Template.class, FileManager.class
        };
        StringBuilder builder = new StringBuilder();
        GeneralDocumentGenerator generator = new GeneralDocumentGenerator();
        for (Class<?> generalClass : generalClasses) {
            String s = generator.generateText(generalClass, locale);
            builder.append(s);
        }
        return builder.toString();
    }

    @SuppressWarnings("unchecked")
    private static String generateProviderDocument(Locale locale) {
        Class<?>[] keyClasses = {
                CommonServiceKeys.class, ProjectServiceKeys.class,
                DomainServiceKeys.class, ProgramServiceKeys.class
        };
        StringBuilder builder = new StringBuilder();
        ProviderDocumentGenerator generator = new ProviderDocumentGenerator();
        for (Class<?> keyClass : keyClasses) {
            Field[] fields = keyClass.getDeclaredFields();
            for (Field field : fields) {
                if (field.getAnnotation(ClassKeyDescription.class) == null) {
                    continue;
                }
                ParameterizedType genericType = (ParameterizedType) field.getGenericType();
                Class<? extends Service> eventClass = (Class<? extends Service>) genericType.getActualTypeArguments()[0];
                String s = generator.generateText(eventClass, locale);
                builder.append(s);
            }
        }
        return builder.toString();
    }

    private static String generateEventDocument(Locale locale) {
        Class<?>[] keyClasses = {
                CommonEventKeys.class, ProjectEventKeys.class,
                DomainEventKeys.class
        };
        StringBuilder builder = new StringBuilder();
        EventDocumentGenerator generator = new EventDocumentGenerator();
        for (Class<?> keyClass : keyClasses) {
            Field[] fields = keyClass.getDeclaredFields();
            for (Field field : fields) {
                if (field.getAnnotation(ClassKeyDescription.class) == null) {
                    continue;
                }
                ParameterizedType genericType = (ParameterizedType) field.getGenericType();
                Class<? extends Event> eventClass = (Class<? extends Event>) genericType.getActualTypeArguments()[0];
                String s = generator.generateText(eventClass, locale);
                builder.append(s);
            }
        }
        return builder.toString();
    }

    private static String generateActionDocument(Locale locale) {
        Class<?>[] keyClasses = {
                CommonActionKeys.class, ProjectActionKeys.class,
                DomainActionKeys.class, ProgramActionKeys.class
        };
        StringBuilder builder = new StringBuilder();
        ActionDocumentGenerator generator = new ActionDocumentGenerator();
        for (Class<?> keyClass : keyClasses) {
            Field[] fields = keyClass.getDeclaredFields();
            for (Field field : fields) {
                if (field.getAnnotation(ClassKeyDescription.class) == null) {
                    continue;
                }
                ParameterizedType genericType = (ParameterizedType) field.getGenericType();
                Class<? extends Action> eventClass = (Class<? extends Action>) genericType.getActualTypeArguments()[0];
                String s = generator.generateText(eventClass, locale);
                builder.append(s);
            }
        }
        return builder.toString();
    }

    private static String generateDataDocument(Locale locale) {
        Class<?>[] keyClasses = {
                CommonDataKeys.class, ProjectDataKeys.class,
                DomainDataKeys.class, ProgramDataKeys.class
        };
        StringBuilder builder = new StringBuilder();
        DataDocumentGenerator generator = new DataDocumentGenerator();
        for (Class<?> keyClass : keyClasses) {
            String s = generator.generateText(keyClass, locale);
            builder.append(s);
        }
        return builder.toString();
    }*/
}
