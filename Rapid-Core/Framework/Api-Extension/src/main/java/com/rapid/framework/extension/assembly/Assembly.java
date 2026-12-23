package com.rapid.framework.extension.assembly;

import androidx.collection.ArrayMap;

import com.rapid.framework.Rapid;
import com.rapid.framework.annotation.Desc;
import com.rapid.framework.annotation.SourceUnit;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.Import;
import com.rapid.framework.extension.annotation.Qualifier;
import com.rapid.util.Pair;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unchecked")
public final class Assembly {
    private final static Map<Class<?>, Assembler<?>> sPresetAssemblers = new ArrayMap<>();
    static {
        Rapid.getInstance().getDataHolder().setOnDataUpdateListener(Assembly::updateInjectedFields);
        sPresetAssemblers.put(SharedPreferences.class, (Assembler<SharedPreferences>) (unitId, identifier) -> {
            return Rapid.getInstance().getSharedPreferences();
        });
    }

    private final static Map<
            @Desc("Imported interface class") Class<?>,
            List<Pair<@Desc("Injected object") Object, @Desc("injected field in object") Field>>>
            sInjectedFields = new ArrayMap<>();

    public static <T> T createInstance(ClassLoader loader, String className) {
        return (T) newObject(loader, className);
    }

    public static Object newObject(ClassLoader loader, String className) {
        try {
            Class<?> aClass = loader.loadClass(className);
            return newObject(aClass);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static <T> T newObject(Class<T> clazz) {
        Constructor<?>[] constructors = clazz.getConstructors();
        if (constructors.length == 0) {
            return null;
        }
        Constructor<?> constructor = constructors[0];
        Annotation[][] parameterAnnotations = constructor.getParameterAnnotations();
        Class<?>[] types = constructor.getParameterTypes();
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            Annotation[] annotations = parameterAnnotations[i];
            args[i] = assemble(types[i], annotations);
        }
        try {
            Object instance = constructor.newInstance(args);
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                Import anImport = field.getAnnotation(Import.class);
                if (anImport == null) {
                    continue;
                }
                Annotation[] annotations = field.getAnnotations();
                Class<?> fieldType = field.getType();
                Object value = assemble(fieldType, annotations, anImport.unitId(), anImport.identifier());
                field.setAccessible(true);
                field.set(instance, value);
                // 记录注入过的字段
                recordInjectedField(fieldType, instance, field);
            }
            return (T) instance;
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static <T> T assemble(Class<T> objectClass) {
        return assemble(objectClass, Rapid.UNIQUE_ID);
    }

    public static <T> T assemble(Class<T> objectClass, int unitId) {
        return assemble(objectClass, unitId, null);
    }

    public static <T> T assemble(Class<T> objectClass, int unitId, String identifier) {
        return assemble(objectClass, null, unitId, identifier);
    }

    public static <T> T assemble(Class<T> objectClass, Annotation[] annotations) {
        SourceUnit annotation = findAnnotation(annotations, SourceUnit.class);
        if (annotation == null) {
            return assemble(objectClass, Rapid.UNIQUE_ID, null);
        } else {
            return assemble(objectClass, annotation.unitId(), annotation.identifier());
        }
    }

    public static <T> T assemble(Class<T> objectClass, Annotation[] annotations, int unitId, String identifier) {
        try {
            AssembleBy assembleBy = objectClass.getAnnotation(AssembleBy.class);
            if (assembleBy == null) {
                if (annotations == null) {
                    return null;
                }
                Assembler<?> presetAssembler = sPresetAssemblers.get(objectClass);
                if (presetAssembler != null) {
                    return (T) presetAssembler.assemble(unitId, identifier);
                }
                DataHolder dataHolder = Rapid.getInstance().getDataHolder();
                Qualifier qualifier = findAnnotation(annotations, Qualifier.class);
                if (qualifier == null) {
                    return dataHolder.getByType(objectClass);
                } else {
                    return dataHolder.getByTypeAndName(objectClass, qualifier.value());
                }
            }
            Assembler<?> assembler = assembleBy.value().newInstance();
            return (T) assembler.assemble(unitId, identifier);
        } catch (IllegalAccessException | InstantiationException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void updateInjectedFields(Key<?> key, Object newValue) {
        List<Pair<Object, Field>> pairs = sInjectedFields.get(key.interfaceClass);
        if (pairs == null) {
            return;
        }
        for (Pair<Object, Field> pair : pairs) {
            try {
                pair.value.set(pair.key, newValue);
                if (pair.key instanceof DIObserver) {
                    ((DIObserver) pair.key).onDIHappened(key, newValue);
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }

    private static void recordInjectedField(Class<?> interfaceClass, Object instance, Field field) {
        List<Pair<Object, Field>> pairs = sInjectedFields.get(interfaceClass);
        if (pairs == null) {
            pairs = new ArrayList<>();
            sInjectedFields.put(interfaceClass, pairs);
        }
        Pair<Object, Field> pair = new Pair<>(instance, field);
        pairs.add(pair);
    }

    private static <T extends Annotation> T findAnnotation(
            Annotation[] annotations, Class<T> clazz) {
        for (Annotation annotation : annotations) {
            if (annotation.annotationType() == clazz) {
                return (T) annotation;
            }
        }
        return null;
    }

}
