package cn.tiecode.android.layout.property.applicator;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import cn.tiecode.api.android.layout.applicator.PropertyApplicator;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 默认属性设置器
 *
 * @author Scave
 */
public class DefaultPropertyApplicator implements PropertyApplicator {
    @Override
    public void apply(Object component, TLYProperty property) {
        Object propValue = TLYOperator.getPropertyValue(property);
        String propName = TLYOperator.getPropertyName(property);
        Class<?> componentClass = component.getClass();
        Method method = tryGetComponentMethod(componentClass, propName, propValue);
        if (method != null) {
            try {
                method.invoke(component, convertValue(method, propValue));
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void applyParent(Object parent, Object component, Class<?> componentClass, TLYProperty property) {
        Object propValue = TLYOperator.getPropertyValue(property);
        String propName = TLYOperator.getPropertyName(property);
        Method method = tryGetParentMethod(parent.getClass(), componentClass, propName, propValue);
        if (method != null) {
            try {
                method.invoke(parent, component, convertValue(method, propValue));
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    private Method tryGetComponentMethod(Class<?> componentClass, String methodName, Object value) {
        Class<?> paramClass = String.class;
        if (value instanceof Integer) {
            paramClass = int.class;
        } else if (value instanceof Long) {
            paramClass = long.class;
        } else if (value instanceof Double) {
            paramClass = double.class;
        } else if (value instanceof Float) {
            paramClass = float.class;
        } else if (value instanceof Boolean) {
            paramClass = boolean.class;
        }
        Method method = getMethod(componentClass, methodName, paramClass);
        if (method == null && value instanceof Number) {
            method = getMethod(componentClass, methodName, numberFallbackParamClass(value));
        }
        if (method == null) {
            method = getMethod(componentClass, methodName, Object.class);
        }
        return method;
    }

    private Method tryGetParentMethod(Class<?> parentClass, Class<?> componentClass, String methodName, Object value) {
        Class<?> paramClass = String.class;
        if (value instanceof Integer) {
            paramClass = int.class;
        } else if (value instanceof Long) {
            paramClass = long.class;
        } else if (value instanceof Double) {
            paramClass = double.class;
        } else if (value instanceof Float) {
            paramClass = float.class;
        } else if (value instanceof Boolean) {
            paramClass = boolean.class;
        }
        Method method = getMethod(parentClass, methodName, componentClass, paramClass);
        if (method == null && value instanceof Number) {
            method = getMethod(parentClass, methodName, componentClass, numberFallbackParamClass(value));
        }
        if (method == null) {
            method = getMethod(parentClass, methodName, componentClass, Object.class);
        }
        return method;
    }

    private Method getMethod(Class<?> clazz, String methodName, Class<?>... paramClasses) {
        try {
            return clazz.getMethod(methodName, paramClasses);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Class<?> numberFallbackParamClass(Object value) {
        if (value instanceof Double) {
            return float.class;
        } else if (value instanceof Float) {
            return double.class;
        } else if (value instanceof Long) {
            return int.class;
        }
        return float.class;
    }

    private Object convertValue(Method method, Object value) {
        if (!(value instanceof Number)) {
            return value;
        }
        Class<?> paramClass = method.getParameterTypes()[method.getParameterTypes().length - 1];
        Number number = (Number) value;
        if (paramClass == int.class || paramClass == Integer.class) {
            return number.intValue();
        } else if (paramClass == long.class || paramClass == Long.class) {
            return number.longValue();
        } else if (paramClass == float.class || paramClass == Float.class) {
            return number.floatValue();
        } else if (paramClass == double.class || paramClass == Double.class) {
            return number.doubleValue();
        }
        return value;
    }
}
