package studio.java.base.lang.java.util.find;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.ParseTask;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.ArrayTypeTree;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.ParameterizedTypeTree;
import org.openjdk.source.tree.PrimitiveTypeTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;
import org.openjdk.tools.javac.code.Symbol;

import java.io.File;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.local.LocalVirtualFile;

public class FindHelper {

    public static String[] erasedParameterTypes(CompileTask task, ExecutableElement method) {
        Types types = task.task.getTypes();
        String[] erasedParameterTypes = new String[method.getParameters().size()];
        for (int i = 0; i < erasedParameterTypes.length; i++) {
            TypeMirror p = method.getParameters().get(i).asType();
            erasedParameterTypes[i] = types.erasure(p).toString();
        }
        return erasedParameterTypes;
    }

    public static MethodTree findMethod(
            ParseTask task, String className, String methodName, String[] erasedParameterTypes) {
        ClassTree classTree = findType(task, className);
        for (Tree member : classTree.getMembers()) {
            if (member.getKind() != Tree.Kind.METHOD) continue;
            MethodTree method = (MethodTree) member;
            if (!method.getName().contentEquals(methodName)) continue;
            if (!isSameMethodType(method, erasedParameterTypes)) continue;
            return method;
        }
        throw new RuntimeException("no method");
    }

    public static VariableTree findField(ParseTask task, String className, String memberName) {
        ClassTree classTree = findType(task, className);
        for (Tree member : classTree.getMembers()) {
            if (member.getKind() != Tree.Kind.VARIABLE) continue;
            VariableTree variable = (VariableTree) member;
            if (!variable.getName().contentEquals(memberName)) continue;
            return variable;
        }
        throw new RuntimeException("no variable");
    }

    public static TypeElement findEnclosingClass(Element element) {
        while (element != null) {
            if (element instanceof TypeElement) {
                return (TypeElement) element;
            }
            element = element.getEnclosingElement();
        }
        return null;
    }

    public static TreePath findEnclosingClass(TreePath path) {
        while (path != null) {
            Tree leaf = path.getLeaf();
            if (leaf.getKind() == Tree.Kind.CLASS) {
                return path;
            }
            path = path.getParentPath();
        }
        return null;
    }

    public static ClassTree findType(ParseTask task, String className) {
        return new FindTypeDeclarationNamed().scan(task.root, className);
    }

    public static File findSourceFile(TypeElement element) {
        Symbol.ClassSymbol symbol = (Symbol.ClassSymbol) element;
        if (symbol.sourcefile == null) {
            return null;
        }
        URI uri = symbol.sourcefile.toUri();
        String scheme = uri.getScheme();
        if (scheme != null && scheme.equals("file")) {
            return new File(uri);
        }
        return null;
    }

    public static ExecutableElement findMethod(
            CompileTask task, String className, String methodName, String[] erasedParameterTypes) {
        TypeElement type = task.task.getElements().getTypeElement(className);
        for (Element member : type.getEnclosedElements()) {
            if (member.getKind() != ElementKind.METHOD) continue;
            ExecutableElement method = (ExecutableElement) member;
            if (isSameMethod(task, method, className, methodName, erasedParameterTypes)) {
                return method;
            }
        }
        return null;
    }

    private static boolean isSameMethod(
            CompileTask task,
            ExecutableElement method,
            String className,
            String methodName,
            String[] erasedParameterTypes) {
        Types types = task.task.getTypes();
        TypeElement parent = (TypeElement) method.getEnclosingElement();
        if (!parent.getQualifiedName().contentEquals(className)) return false;
        if (!method.getSimpleName().contentEquals(methodName)) return false;
        if (method.getParameters().size() != erasedParameterTypes.length) return false;
        for (int i = 0; i < erasedParameterTypes.length; i++) {
            TypeMirror erasure = types.erasure(method.getParameters().get(i).asType());
            boolean same = erasure.toString().equals(erasedParameterTypes[i]);
            if (!same) return false;
        }
        return true;
    }

    private static boolean isSameMethodType(MethodTree candidate, String[] erasedParameterTypes) {
        if (candidate.getParameters().size() != erasedParameterTypes.length) {
            return false;
        }
        for (int i = 0; i < candidate.getParameters().size(); i++) {
            if (!typeMatches(candidate.getParameters().get(i).getType(), erasedParameterTypes[i])) {
                return false;
            }
        }
        return true;
    }

    private static boolean typeMatches(Tree candidate, String erasedType) {
        if (candidate instanceof ParameterizedTypeTree) {
            ParameterizedTypeTree parameterized = (ParameterizedTypeTree) candidate;
            return typeMatches(parameterized.getType(), erasedType);
        }
        if (candidate instanceof PrimitiveTypeTree) {
            return candidate.toString().equals(erasedType);
        }
        if (candidate instanceof IdentifierTree) {
            String simpleName = candidate.toString();
            return erasedType.endsWith(simpleName);
        }
        if (candidate instanceof MemberSelectTree) {
            return candidate.toString().equals(erasedType);
        }
        if (candidate instanceof ArrayTypeTree) {
            ArrayTypeTree array = (ArrayTypeTree) candidate;
            if (!erasedType.endsWith("[]")) return false;
            String erasedElement = erasedType.substring(0, erasedType.length() - "[]".length());
            return typeMatches(array.getType(), erasedElement);
        }
        return true;
    }

    public static Location location(CompileTask task, TreePath path) {
        return location(task, path, "");
    }

    public static Location location(CompileTask task, TreePath path, CharSequence name) {
        LineMap lines = path.getCompilationUnit().getLineMap();
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        int start = (int) pos.getStartPosition(path.getCompilationUnit(), path.getLeaf());
        int end = (int) pos.getEndPosition(path.getCompilationUnit(), path.getLeaf());
        if (name.length() > 0) {
            start = FindHelper.findNameIn(path.getCompilationUnit(), name, start, end);
            end = start + name.length();
        }
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        Position startPos = new Position(startLine - 1, startColumn - 1);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        Position endPos = new Position(endLine - 1, endColumn - 1);
        Range range = new Range(startPos, endPos);
        URI uri = path.getCompilationUnit().getSourceFile().toUri();
        return new Location(new LocalVirtualFile(uri), range);
    }

    public static int findNameIn(CompilationUnitTree root, CharSequence name, int start, int end) {
        if ("*".contentEquals(name)) {
            return -1;
        }
        CharSequence contents;
        try {
            contents = root.getSourceFile().getCharContent(true);
            Matcher matcher = Pattern.compile("\\b" + name + "\\b").matcher(contents);
            matcher.region(start, end);
            if (matcher.find()) {
                return matcher.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static boolean isImplOfInterface(TypeElement classEl, TypeElement interfaceEl) {
        for (TypeMirror anInterface : classEl.getInterfaces()) {
            if (anInterface.equals(interfaceEl.asType())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isInterfaceMethod(ExecutableElement element) {
        Element enclosingElement = element.getEnclosingElement();
        return enclosingElement.getKind() == ElementKind.INTERFACE;
    }
}
