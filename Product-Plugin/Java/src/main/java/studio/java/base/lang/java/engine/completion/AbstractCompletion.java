package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.completion.CompletionData;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.type.TypeKind;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;
import org.openjdk.tools.javac.code.Symbol;

import java.util.List;
import java.util.Set;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.find.FindHelper;
import studio.java.base.lang.java.engine.hover.ShortTypePrinter;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

public abstract class AbstractCompletion implements Completion {

    protected CompilerService compiler;

    public AbstractCompletion(CompilerService compiler) {
        this.compiler = compiler;
    }

    static String simpleName(String className) {
        String result;
        int dot = className.lastIndexOf('.');
        int dollar = className.indexOf('$');
        if (dollar != -1) {
            String subName = className.substring(dollar + 1);
            if (dot != -1) {
                result = className.substring(dot + 1) + '.' + subName;
            } else {
                result = className + '.' + subName;
            }
        } else {
            if (dot != -1) {
                result = className.substring(dot + 1);
            } else {
                result = className;
            }
        }
        return result;
    }

    CompletionItem packageItem(String name) {
        CompletionItem i = new CompletionItem();
        i.label = name;
        i.kind = CompletionItemKind.Module;
        i.insertText = name;
        return i;
    }

    CompletionItem snippetItem(String label, String snippet) {
        CompletionItem i = new CompletionItem();
        i.label = label;
        i.kind = CompletionItemKind.Snippet;
        i.insertText = snippet;
        return i;
    }

    CompletionItem item(CompileTask task, Element element) {
        if (element.getKind() == ElementKind.METHOD) throw new RuntimeException("method");
        CompletionItem i = new CompletionItem();
        i.label = element.getSimpleName().toString();
        i.kind = kind(element);
        if (element instanceof Symbol.VarSymbol) //显示变量类型
            i.detail = String.valueOf(((Symbol.VarSymbol) element).type);
        else
            i.detail = element.toString();
        i.insertText = i.label;
        return i;
    }

    CompletionItem method(ExecutableElement element, boolean addParens) {
        CompletionItem item = new CompletionItem();
        item.label = element.getSimpleName().toString();
        item.kind = CompletionItemKind.Method;
        TypeMirror returnType = element.getReturnType();
        List<? extends VariableElement> parameters = element.getParameters();
        String info = "";
        if (returnType != null) {
            info += ShortTypePrinter.NO_PACKAGE.print(returnType);
            info += " ";
        }
        info += element.getSimpleName() + "(";
        if (parameters != null) {
            for (int j = 0, size = parameters.size(); j < size; j++) {
                if (j > 0) {
                    info += ",";
                }
                VariableElement parameter = parameters.get(j);
                String type = ShortTypePrinter.NO_PACKAGE.print(parameter.asType());
                info += type;
                Name name = parameter.getSimpleName();
                if (name != null) {
                    info += " ";
                    info += name;
                }
            }
        }
        info += ")";
        item.detail = info;
        if (addParens) {
            if (parameters == null || parameters.isEmpty()) {
                item.insertText = element.getSimpleName() + "()";
            } else {
                item.insertText = element.getSimpleName() + "(";
            }
        }
        //item.data = data(task, element, 0);
        return item;
    }

    CompletionItem method(CompileTask task,
                                  ExecutableElement element, ExecutableType executableType, TreePath path) {
        CompletionItem item = new CompletionItem();
        item.label = element.getSimpleName().toString();
        item.kind = CompletionItemKind.Method;
        Tree leaf = path.getLeaf();
        int indent = EditHelper.indent(task.task, task.root(), leaf);
        String text = "@Override\n";
        text += EditHelper.printSpace(indent);
        Set<Modifier> modifiers = element.getModifiers();
        if (modifiers.contains(Modifier.PUBLIC)) {
            text += "public";
        } else if (modifiers.contains(Modifier.PROTECTED)) {
            text += "protected";
        }
        text += " ";
        String methodStub = PrintHelper.printExecuteMethodStub(element, executableType);
        item.detail = methodStub;
        text += methodStub;
        text += " {\n";
        text += EditHelper.printSpace(indent + 4);
        TypeMirror returnType = executableType.getReturnType();
        if (FindHelper.isInterfaceMethod(element)) {
            if (returnType != null && returnType.getKind() != TypeKind.VOID) {
                text += "return ";
                switch (returnType.getKind()) {
                    case BOOLEAN:
                        text += "false;";
                        break;
                    case INT:
                    case LONG:
                    case FLOAT:
                    case DOUBLE:
                    case BYTE:
                        text += "0;";
                        break;
                    case CHAR:
                        text += "' ';";
                        break;
                    default:
                        text += "null;";
                        break;
                }
            }
            text += "\n";
        } else {
            if (returnType != null && returnType.getKind() != TypeKind.VOID) {
                text += "return ";
            }
            text += "super." + item.label + "(";
            text += PrintHelper.printExecuteParameterNames(element, executableType);
            text += ");\n";
        }
        text += EditHelper.printSpace(indent);
        text += "}";
        item.insertText = text;
        return item;
    }

    CompletionItem keyword(String keyword) {
        CompletionItem i = new CompletionItem();
        i.label = keyword;
        i.kind = CompletionItemKind.Keyword;
        i.detail = "keyword";
        i.insertText = keyword;
        i.sortText = String.format("%02d%s", Priority.KEYWORD, i.label);
        return i;
    }

    int kind(Element e) {
        switch (e.getKind()) {
            case ANNOTATION_TYPE:
                return CompletionItemKind.Interface;
            case CLASS:
                return CompletionItemKind.Class;
            case CONSTRUCTOR:
                return CompletionItemKind.Constructor;
            case ENUM:
                return CompletionItemKind.Enum;
            case ENUM_CONSTANT:
                return CompletionItemKind.EnumMember;
            case EXCEPTION_PARAMETER:
                return CompletionItemKind.Property;
            case FIELD:
                return CompletionItemKind.Field;
            case STATIC_INIT:
            case INSTANCE_INIT:
                return CompletionItemKind.Function;
            case INTERFACE:
                return CompletionItemKind.Interface;
            case LOCAL_VARIABLE:
                return CompletionItemKind.Variable;
            case METHOD:
                return CompletionItemKind.Method;
            case PACKAGE:
                return CompletionItemKind.Module;
            case PARAMETER:
                return CompletionItemKind.Property;
            case RESOURCE_VARIABLE:
                return CompletionItemKind.Variable;
            case TYPE_PARAMETER:
                return CompletionItemKind.TypeParameter;
            case OTHER:
            default:
                return CompletionItemKind.Text;
        }
    }

    CompletionData data(CompileTask task, Element element, int overloads) {
        CompletionData data = new CompletionData();
        if (element instanceof TypeElement) {
            TypeElement type = (TypeElement) element;
            data.className = type.getQualifiedName().toString();
        } else if (element.getKind() == ElementKind.FIELD) {
            VariableElement field = (VariableElement) element;
            TypeElement type = (TypeElement) field.getEnclosingElement();
            data.className = type.getQualifiedName().toString();
            data.memberName = field.getSimpleName().toString();
        } else if (element instanceof ExecutableElement) {
            Types types = task.task.getTypes();
            ExecutableElement method = (ExecutableElement) element;
            TypeElement type = (TypeElement) method.getEnclosingElement();
            data.className = type.getQualifiedName().toString();
            data.memberName = method.getSimpleName().toString();
            data.erasedParameterTypes = new String[method.getParameters().size()];
            for (int i = 0; i < data.erasedParameterTypes.length; i++) {
                TypeMirror p = method.getParameters().get(i).asType();
                data.erasedParameterTypes[i] = types.erasure(p).toString();
            }
            data.plusOverloads = overloads - 1;
        } else {
            return null;
        }
        return data;
    }
}
