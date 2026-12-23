package studio.java.base.lang.java.engine.rewrite.util;

import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.ArrayType;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.util.List;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public final class EditHelper {
    final JavacTask task;

    public EditHelper(JavacTask task) {
        this.task = task;
    }

    public TextEdit removeTree(CompilationUnitTree root, Tree remove) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        LineMap lines = root.getLineMap();
        long start = pos.getStartPosition(root, remove);
        long end = pos.getEndPosition(root, remove);
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        Position startPos = new Position(startLine - 1, startColumn - 1);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        Position endPos = new Position(endLine - 1, endColumn - 1);
        Range range = new Range(startPos, endPos);
        return new TextEdit(range, "");
    }

    public static String printMethod(ExecutableElement method, ExecutableType parameterizedType) {
        StringBuilder buf = new StringBuilder();
        // TODO leading \n is extra, but needed for indent replaceAll trick
        buf.append("\n@Override\n");
        if (method.getModifiers().contains(Modifier.PUBLIC)) {
            buf.append("public ");
        }
        if (method.getModifiers().contains(Modifier.PROTECTED)) {
            buf.append("protected ");
        }
        buf.append(EditHelper.printType(parameterizedType.getReturnType())).append(" ");
        buf.append(method.getSimpleName()).append("(");
        buf.append(printParameters(method, parameterizedType));
        buf.append(") {\n    // TODO\n}");
        return buf.toString();
    }

    private static String printParameters(ExecutableElement method, ExecutableType parameterizedType) {
        StringJoiner join = new StringJoiner(", ");
        for (int i = 0; i < parameterizedType.getParameterTypes().size(); i++) {
            String type = EditHelper.printType(parameterizedType.getParameterTypes().get(i));
            Name name = method.getParameters().get(i).getSimpleName();
            join.add(type + " " + name);
        }
        return join.toString();
    }

    public static String printType(TypeMirror type) {
        if (type instanceof DeclaredType) {
            DeclaredType declared = (DeclaredType) type;
            String string = printTypeName((TypeElement) declared.asElement());
            if (!declared.getTypeArguments().isEmpty()) {
                string = string + "<" + printTypeParameters(declared.getTypeArguments()) + ">";
            }
            return string;
        } else if (type instanceof ArrayType) {
            ArrayType array = (ArrayType) type;
            return printType(array.getComponentType()) + "[]";
        } else {
            return type.toString();
        }
    }

    private static String printTypeParameters(List<? extends TypeMirror> arguments) {
        StringJoiner join = new StringJoiner(", ");
        for (TypeMirror a : arguments) {
            join.add(printType(a));
        }
        return join.toString();
    }

    public static String printTypeName(TypeElement type) {
        if (type.getEnclosingElement() instanceof TypeElement) {
            return printTypeName((TypeElement) type.getEnclosingElement()) + "." + type.getSimpleName();
        }
        return type.getSimpleName().toString();
    }

    public static int indent(JavacTask task, CompilationUnitTree root, Tree leaf) {
        Trees trees = Trees.instance(task);
        Tree posTree = leaf;
        TreePath path = trees.getPath(root, leaf);
        TreePath parentPath = path.getParentPath();
        if (parentPath != null) {
            Tree parentTree = parentPath.getLeaf();
            if (parentTree.getKind() == Tree.Kind.NEW_CLASS) {
                posTree = parentTree;
                TreePath grandpaPath = parentPath.getParentPath();
                if (grandpaPath != null) {
                    posTree = grandpaPath.getLeaf();
                }
            }
        }
        SourcePositions pos = trees.getSourcePositions();
        LineMap lines = root.getLineMap();
        long startOfTree = pos.getStartPosition(root, posTree);
        long startOfLine = lines.getStartPosition(lines.getLineNumber(startOfTree));
        return (int) (startOfTree - startOfLine);
    }

    public static Position insertBefore(JavacTask task, CompilationUnitTree root, Tree member) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        LineMap lines = root.getLineMap();
        long start = pos.getStartPosition(root, member);
        int line = (int) lines.getLineNumber(start);
        return new Position(line - 1, 0);
    }

    public static Position insertAfter(JavacTask task, CompilationUnitTree root, Tree member) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        LineMap lines = root.getLineMap();
        long end = pos.getEndPosition(root, member);
        int line = (int) lines.getLineNumber(end);
        return new Position(line, 0);
    }

    public static Position insertAtEndOfClass(JavacTask task, CompilationUnitTree root, ClassTree leaf) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        LineMap lines = root.getLineMap();
        long end = pos.getEndPosition(root, leaf);
        int line = (int) lines.getLineNumber(end);
        return new Position(line - 1, 0);
    }

    public static String printSpace(int count) {
        String text = "";
        for (int i = 0; i < count; i++) {
            text += " ";
        }
        return text;
    }

    public static String getHumpName(Name name) {
        String text = name.toString();
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
