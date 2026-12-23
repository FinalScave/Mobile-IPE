package studio.java.base.lang.java.engine.rewrite.util;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.util.find.FindHelper;

import com.rapid.util.function.Consumer;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class RenameHelper {
    final CompileTask task;

    public RenameHelper(CompileTask task) {
        this.task = task;
    }

    public TextEdit[] renameVariable(CompilationUnitTree root, TreePath rename, String newName) {
        Trees trees = Trees.instance(task.task);
        Element target = trees.getElement(rename);
        List<TreePath> found = findVariableReferences(root, target);
        return replaceAll(found, newName);
    }

    public Map<File, TextEdit[]> renameMethod(
            List<CompilationUnitTree> roots,
            String className,
            String methodName,
            String[] erasedParameterTypes,
            String newName) {
        HashMap<File, TextEdit[]> allEdits = new HashMap<File, TextEdit[]>();
        ExecutableElement method = FindHelper.findMethod(task, className, methodName, erasedParameterTypes);
        for (CompilationUnitTree root : roots) {
            File file = new File(root.getSourceFile().toUri());
            List<TreePath> references = findMethodReferences(root, method);
            if (references.isEmpty()) continue;
            TextEdit[] fileEdits = replaceAll(references, newName);
            allEdits.put(file, fileEdits);
        }
        return allEdits;
    }

    public Map<File, TextEdit[]> renameField(
            List<CompilationUnitTree> roots, String className, String fieldName, String newName) {
        HashMap<File, TextEdit[]> allEdits = new HashMap<File, TextEdit[]>();
        for (CompilationUnitTree root : roots) {
            File file = new File(root.getSourceFile().toUri());
            List<TreePath> references = findFieldReferences(root, className, fieldName);
            if (references.isEmpty()) continue;
            TextEdit[] fileEdits = replaceAll(references, newName);
            allEdits.put(file, fileEdits);
        }
        return allEdits;
    }

    private List<TreePath> findVariableReferences(CompilationUnitTree root, Element target) {
        Trees trees = Trees.instance(task.task);
        ArrayList<TreePath> found = new ArrayList<TreePath>();
        Consumer<TreePath> forEach =
                path -> {
                    Element candidate = trees.getElement(path);
                    if (target.equals(candidate)) {
                        found.add(path);
                    }
                };
        new FindReferences().scan(root, forEach);
        return found;
    }

    private List<TreePath> findFieldReferences(CompilationUnitTree root, String className, String fieldName) {
        List<TreePath> found = new ArrayList<TreePath>();
        Consumer<TreePath> forEach =
                path -> {
                    if (isFieldReference(path, className, fieldName)) {
                        found.add(path);
                    }
                };
        new FindFieldReferences().scan(root, forEach);
        return found;
    }

    private boolean isFieldReference(TreePath path, String className, String fieldName) {
        Trees trees = Trees.instance(task.task);
        Element candidate = trees.getElement(path);
        if (!(candidate instanceof VariableElement)) return false;
        VariableElement variable = (VariableElement) candidate;
        if (!variable.getSimpleName().contentEquals(fieldName)) return false;
        if (!(variable.getEnclosingElement() instanceof TypeElement)) return false;
        TypeElement parent = (TypeElement) variable.getEnclosingElement();
        if (!parent.getQualifiedName().contentEquals(className)) return false;
        return true;
    }

    private List<TreePath> findMethodReferences(CompilationUnitTree root, ExecutableElement find) {
        Trees trees = Trees.instance(task.task);
        ArrayList<TreePath> found = new ArrayList<TreePath>();
        Consumer<TreePath> forEach =
                path -> {
                    Element candidate = trees.getElement(path);
                    if (find.equals(candidate)) {
                        found.add(path);
                    }
                };
        new FindMethodReferences().scan(root, forEach);
        return found;
    }

    private TextEdit[] replaceAll(List<TreePath> found, String newName) {
        Trees trees = Trees.instance(task.task);
        SourcePositions pos = trees.getSourcePositions();
        TextEdit[] edits = new TextEdit[found.size()];
        int i = 0;
        for (TreePath f : found) {
            CompilationUnitTree root = f.getCompilationUnit();
            LineMap lines = root.getLineMap();
            long startPos = pos.getStartPosition(root, f.getLeaf());
            long endPos = pos.getEndPosition(root, f.getLeaf());
            if (f.getLeaf() instanceof VariableTree) {
                VariableTree variable = (VariableTree) f.getLeaf();
                startPos = findName(root, startPos, variable.getName());
                endPos = startPos + variable.getName().length();
            }
            if (f.getLeaf() instanceof MethodTree) {
                MethodTree method = (MethodTree) f.getLeaf();
                startPos = pos.getEndPosition(root, method.getReturnType());
                startPos = findName(root, startPos, method.getName());
                endPos = startPos + method.getName().length();
            }
            if (f.getLeaf() instanceof MemberReferenceTree) {
                MemberReferenceTree select = (MemberReferenceTree) f.getLeaf();
                startPos = pos.getEndPosition(root, select.getQualifierExpression());
                startPos = findName(root, startPos, select.getName());
                endPos = startPos + select.getName().length();
            }
            if (f.getLeaf() instanceof MemberSelectTree) {
                MemberSelectTree select = (MemberSelectTree) f.getLeaf();
                startPos = pos.getEndPosition(root, select.getExpression());
                startPos = findName(root, startPos, select.getIdentifier());
                endPos = startPos + select.getIdentifier().length();
            }
            int startLine = (int) lines.getLineNumber(startPos);
            int startColumn = (int) lines.getColumnNumber(startPos);
            int endLine = (int) lines.getLineNumber(endPos);
            int endColumn = (int) lines.getColumnNumber(endPos);
            Range range = new Range(new Position(startLine - 1, startColumn - 1), new Position(endLine - 1, endColumn - 1));
            edits[i++] = new TextEdit(range, newName);
        }
        return edits;
    }

    private long findName(CompilationUnitTree root, long startPos, CharSequence name) {
        try {
            CharSequence contents = root.getSourceFile().getCharContent(true);
            Matcher matcher = Pattern.compile("\\b" + name + "\\b").matcher(contents);
            if (matcher.find((int) startPos)) {
                return matcher.start();
            }
            return startPos;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
