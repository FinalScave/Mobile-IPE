package studio.java.base.lang.java.engine.element;

import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.element.Element;
import com.rapid.api.lang.engine.element.ElementProvider;
import com.rapid.api.lang.engine.element.TypeElement;
import com.rapid.api.lang.engine.element.ValuedElement;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LiteralTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;
import org.openjdk.tools.javac.code.Type;
import org.openjdk.tools.javac.tree.JCTree;
import org.openjdk.tools.javac.tree.Pretty;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.element.JavaElement;
import studio.java.base.lang.java.element.JavaMethod;
import studio.java.base.lang.java.element.JavaType;
import studio.java.base.lang.java.element.JavaValue;
import studio.java.base.lang.java.element.JavaVariable;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.util.RangeHelper;
import studio.java.base.lang.java.util.find.FindCursorElementTree;

public class JavaElementProvider extends JavaProvider implements ElementProvider {
    public JavaElementProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public Element element(DocumentPosition documentPosition) {
        LocalVirtualFile session = (LocalVirtualFile) documentPosition.virtualFile;
        int line = documentPosition.position.line + 1;
        int column = documentPosition.position.character + 1;

        try (CompileTask task = context.compiler().compile(session.getPhysicalFile())) {
            CompilationUnitTree root = task.root();
            Trees trees = Trees.instance(task.task);
            long position = root.getLineMap().getPosition(line, column);
            Tree tree = new FindCursorElementTree(task.task).scan(root, position);
            if (tree == null) return null;
            org.openjdk.javax.lang.model.element.Element treeEl = trees.getElement(trees.getPath(root, tree));
            JavaElement element;
            if (tree instanceof LiteralTree) {
                element = transLiteral((JCTree.JCLiteral) tree);
            } else {
                element = transElement(treeEl);
            }
            if (element != null) {
                SourcePositions positions = trees.getSourcePositions();
                long start = positions.getStartPosition(root, tree);
                long end = positions.getEndPosition(root, tree);
                element.virtualFile = session;
                element.range = RangeHelper.range(root, start, end);
                try {
                    StringWriter writer = new StringWriter();
                    Pretty pretty = new Pretty(writer, false);
                    pretty.print(tree);
                    element.text = writer.toString();
                    writer.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return element;
        }
    }

    private JavaElement transLiteral(JCTree.JCLiteral literal) {
        JavaValue value = new JavaValue();
        value.value = literal.value;
        switch (literal.getKind()) {
            case INT_LITERAL:
                value.valueKind = ValuedElement.ValueKind.INTEGER;
                break;
            case LONG_LITERAL:
                value.valueKind = ValuedElement.ValueKind.LONG;
                break;
            case FLOAT_LITERAL:
                value.valueKind = ValuedElement.ValueKind.FLOAT;
                break;
            case DOUBLE_LITERAL:
                value.valueKind = ValuedElement.ValueKind.DOUBLE;
                break;
            case CHAR_LITERAL:
                value.valueKind = ValuedElement.ValueKind.CHAR;
                break;
            case STRING_LITERAL:
                value.valueKind = ValuedElement.ValueKind.STRING;
                break;
            case BOOLEAN_LITERAL:
                value.valueKind = ValuedElement.ValueKind.BOOLEAN;
                break;
            case NULL_LITERAL:
                value.valueKind = ValuedElement.ValueKind.NULL;
                break;
        }
        return value;
    }

    private JavaElement transElement(org.openjdk.javax.lang.model.element.Element element) {
        switch (element.getKind()) {
            case LOCAL_VARIABLE:
            case PARAMETER:
            case FIELD: {
                VariableElement varEl = (VariableElement) element;
                JavaVariable variable = new JavaVariable();
                variable.name = String.valueOf(varEl.getSimpleName());
                variable.constValue = varEl.getConstantValue();
                Type type = (Type) varEl.asType();
                JavaType typeElement = (JavaType) transElement(type.asElement());
                switch (type.getTag()) {
                    case INT:
                        typeElement.typeKind = TypeElement.TypeKind.INT;
                        break;
                    case SHORT:
                        typeElement.typeKind = TypeElement.TypeKind.SHORT;
                        break;
                    case LONG:
                        typeElement.typeKind = TypeElement.TypeKind.LONG;
                        break;
                    case CHAR:
                        typeElement.typeKind = TypeElement.TypeKind.CHAR;
                        break;
                    case BOOLEAN:
                        typeElement.typeKind = TypeElement.TypeKind.BOOLEAN;
                        break;
                    case BYTE:
                        typeElement.typeKind = TypeElement.TypeKind.BYTE;
                        break;
                    case FLOAT:
                        typeElement.typeKind = TypeElement.TypeKind.FLOAT;
                        break;
                    case DOUBLE:
                        typeElement.typeKind = TypeElement.TypeKind.DOUBLE;
                        break;
                    case VOID:
                        typeElement.typeKind = TypeElement.TypeKind.VOID;
                        break;
                    case CLASS:
                        typeElement.typeKind = TypeElement.TypeKind.CLASS;
                        break;
                    case ARRAY:
                        Type.ArrayType arrayType = (Type.ArrayType) type;
                        typeElement = (JavaType) transElement(arrayType.elemtype.asElement());
                        typeElement.typeKind = TypeElement.TypeKind.ARRAY;
                        break;
                }
                variable.type = typeElement;
                if (varEl.getKind() != ElementKind.PARAMETER) {
                    org.openjdk.javax.lang.model.element.Element enclEl = varEl.getEnclosingElement();
                    if (enclEl != null) {
                        variable.parent = transElement(enclEl);
                    }
                }
                return variable;
            }
            case METHOD: {
                ExecutableElement methEl = (ExecutableElement) element;
                JavaMethod method = new JavaMethod();
                method.name = String.valueOf(methEl.getSimpleName());
                method.returnType = (TypeElement) transElement(((Type) methEl.getReturnType()).asElement());
                List<? extends VariableElement> parameters = methEl.getParameters();
                if (parameters != null) {
                    for (VariableElement parameter : parameters) {
                        JavaVariable param = (JavaVariable) transElement(parameter);
                        method.addParameter(param);
                    }
                }
                org.openjdk.javax.lang.model.element.Element enclEl = methEl.getEnclosingElement();
                if (enclEl != null) {
                    method.parent = transElement(enclEl);
                }
                return method;
            }
            case CLASS:
            case INTERFACE:
            case ENUM: {
                org.openjdk.javax.lang.model.element.TypeElement typeEl = (org.openjdk.javax.lang.model.element.TypeElement) element;
                JavaType type = new JavaType();
                type.name = String.valueOf(typeEl.getSimpleName());
                type.qualifiedName = String.valueOf(typeEl.getQualifiedName());
                org.openjdk.javax.lang.model.element.Element enclEl = typeEl.getEnclosingElement();
                if (enclEl != null) {
                    type.parent = transElement(enclEl);
                }
                return type;
            }
        }
        return null;
    }
}
