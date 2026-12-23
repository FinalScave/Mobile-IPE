package studio.java.base.lang.java.engine.completion;

import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.ArrayType;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.tools.javac.code.Type;

import java.util.List;

import studio.java.base.lang.java.engine.hover.ShortTypePrinter;

public class PrintHelper {
    public static String printMethod(ExecutableElement method,
                                     ExecutableType parameterizedType,
                                     MethodTree source) {
        StringBuilder buf = new StringBuilder();
        buf.append("@Override\n");
        if (method.getModifiers().contains(Modifier.PUBLIC)) {
            buf.append("public ");
        }
        if (method.getModifiers().contains(Modifier.PROTECTED)) {
            buf.append("protected ");
        }

        buf.append(PrintHelper.printType(parameterizedType.getReturnType())).append(" ");

        buf.append(method.getSimpleName()).append("(");
        if (source == null) {
            buf.append(printParameters(parameterizedType, method));
        } else {
            buf.append(printParameters(parameterizedType, source));
        }
        buf.append(") {\n    ");
        //buf.append(printBody(method, source));
        buf.append("\n}");
        return buf.toString();
    }

    public static String printMethod(ExecutableElement method,
                                     ExecutableType parameterizedType,
                                     ExecutableElement source) {
        StringBuilder buf = new StringBuilder();
        buf.append("@Override\n");
        if (method.getModifiers().contains(Modifier.PUBLIC)) {
            buf.append("public ");
        }
        if (method.getModifiers().contains(Modifier.PROTECTED)) {
            buf.append("protected ");
        }

        buf.append(PrintHelper.printType(parameterizedType.getReturnType())).append(" ");

        buf.append(method.getSimpleName()).append("(");
        if (source == null) {
            buf.append(printParameters(parameterizedType, method));
        } else {
            buf.append(printParameters(parameterizedType, source));
        }
        buf.append(") ");
        if (method.getThrownTypes() != null && !method.getThrownTypes().isEmpty()) {
            // buf.append(printThrows(method.getThrownTypes()));
            buf.append(" ");
        }
        buf.append("{\n\t");
        //buf.append(printBody(method, source));
        buf.append("\n}");
        return buf.toString();
    }

    /**
     * Prints parameters given the source method that contains parameter names
     *
     * @param method element from the .class file
     * @param source element from the .java file
     * @return Formatted string that represents the methods parameters with proper names
     */
    public static String printParameters(ExecutableType method, MethodTree source) {
        StringJoiner join = new StringJoiner(", ");
        for (int i = 0; i < method.getParameterTypes().size(); i++) {
            String type = printType(method.getParameterTypes().get(i));
            Name name = source.getParameters().get(i).getName();
            join.add(type + " " + name);
        }
        return join.toString();
    }

    public static String printParameters(ExecutableType method, ExecutableElement source) {
        StringJoiner join = new StringJoiner(", ");
        for (int i = 0; i < method.getParameterTypes().size(); i++) {
            String type = printType(method.getParameterTypes().get(i));
            Name name = source.getParameters().get(i).getSimpleName();
            join.add(type + " " + name);
        }
        return join.toString();
    }

    public static String printType(TypeMirror type) {
        return printType(type, false);
    }

    public static String printType(TypeMirror type, boolean fullName) {
        if (type instanceof DeclaredType) {
            DeclaredType declared = (DeclaredType) type;
            if (declared instanceof Type.ClassType) {
                Type.ClassType classType = (Type.ClassType) declared;
                if (classType.all_interfaces_field != null &&
                        !classType.all_interfaces_field.isEmpty()) {
                    Type next = classType.all_interfaces_field.get(0);
                    declared = (DeclaredType) next;
                }
            }
            TypeElement element = (TypeElement) declared.asElement();
            String string = String.valueOf(element.getSimpleName());
            if (!declared.getTypeArguments().isEmpty()) {
                string = string + "<" + printTypeParameters(declared.getTypeArguments()) + ">";
            }
            return string;
        } else if (type instanceof ArrayType) {
            ArrayType arrayType = (ArrayType) type;
            if (!fullName) {
                return printType(arrayType.getComponentType()) + "[]";
            } else {
                return arrayType.toString();
            }
        } else if (type instanceof Type.TypeVar) {
            Type.TypeVar typeVar = ((Type.TypeVar) type);
            if (typeVar.isCaptured()) {
                return "? extends " + printType(typeVar.getUpperBound(), fullName);
            }
            return typeVar.toString();
        } else {
            if (fullName) {
                return type.toString();
            } else {
                return getSimpleName(type.toString());
            }
        }
    }

    public static String printTypeParameters(List<? extends TypeMirror> arguments) {
        StringJoiner join = new StringJoiner(", ");
        for (TypeMirror a : arguments) {
            join.add(printType(a));
        }
        return join.toString();
    }

    static String getSimpleName(String name) {
        int index = name.lastIndexOf('.');
        if (index != -1) {
            return name.substring(index + 1);
        }
        return name;
    }

    public static String printExecuteMethodStub(ExecutableElement element, ExecutableType executableType) {
        String result = "";
        TypeMirror returnType = executableType.getReturnType();
        result += ShortTypePrinter.NO_PACKAGE.print(returnType);
        result += " ";
        result += element.getSimpleName();
        result += "(";
        List<? extends VariableElement> parameters = element.getParameters();
        List<? extends TypeMirror> parameterTypes = executableType.getParameterTypes();
        if (parameters != null) {
            for (int i = 0, size = parameters.size(); i < size; i++) {
                if (i > 0) {
                    result += ",";
                }
                VariableElement parameter = parameters.get(i);
                String type = ShortTypePrinter.NO_PACKAGE.print(parameterTypes.get(i));
                result += type;
                String paramName;
                String simpleName = parameter.getSimpleName().toString();
                if (simpleName.equals("arg" + i)) {
                    String erasedType;
                    int index = type.indexOf('<');
                    if (index == -1) {
                        erasedType = type;
                    } else {
                        erasedType = type.substring(0, index);
                    }
                    paramName = Character.toLowerCase(erasedType.charAt(0)) + erasedType.substring(1);
                } else {
                    paramName = simpleName;
                }
                result += " ";
                result += paramName;
            }
        }
        result += ")";
        return result;
    }

    public static String printExecuteParameterNames(ExecutableElement element, ExecutableType executableType) {
        String result = "";
        List<? extends VariableElement> parameters = element.getParameters();
        List<? extends TypeMirror> parameterTypes = executableType.getParameterTypes();
        if (parameters != null) {
            for (int i = 0; i < parameters.size(); i++) {
                VariableElement parameter = parameters.get(i);
                if (i > 0) {
                    result += ",";
                }
                String paramName;
                String simpleName = parameter.getSimpleName().toString();
                if (simpleName.equals("arg" + i)) {
                    TypeMirror typeMirror = parameterTypes.get(i);
                    String type = typeMirror.toString();
                    int index = type.indexOf('<');
                    if (index != -1) {
                        type = type.substring(0, index);
                    }
                    paramName = Character.toLowerCase(type.charAt(0)) + type.substring(1);
                } else {
                    paramName = simpleName;
                }
                result += paramName;
            }
        }
        return result;
    }
}
