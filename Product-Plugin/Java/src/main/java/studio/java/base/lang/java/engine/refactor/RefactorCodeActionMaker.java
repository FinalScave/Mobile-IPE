package studio.java.base.lang.java.engine.refactor;

import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.action.CodeActionMaker;
import studio.java.base.lang.java.engine.action.FindMethodDeclarationAt;
import studio.java.base.lang.java.util.find.FindTypeDeclarationAt;
import studio.java.base.lang.java.engine.rewrite.impl.OverrideInheritedMethod;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.util.Elements;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

public class RefactorCodeActionMaker extends CodeActionMaker {

    public RefactorCodeActionMaker(CompilerService compiler) {
        super(compiler);
    }

    public List<CodeAction> codeActions(DocumentRange documentRange) {
        long start = System.currentTimeMillis();
        File file = ((LocalVirtualFile) documentRange.virtualFile).getPhysicalFile();
        // TODO this get-map / convert-to-CodeAction split is an ugly workaround of the fact that we need a new compile
        // task to generate the code actions
        // If we switch to resolving code actions asynchronously using Command, that will fix this problem.
        Map<String, WorkspaceRewrite> rewrites = new TreeMap<>();
        try (CompileTask task = compiler.compile(file)) {
            long elapsed = System.currentTimeMillis() - start;
            LOG.info(String.format("...compiled in %d ms", elapsed));
            LineMap lines = task.root().getLineMap();
            long cursor = lines.getPosition(
                    documentRange.range.start.line + 1, documentRange.range.start.character + 1);
            rewrites.putAll(overrideInheritedMethods(task, file, cursor));
        }
        List<CodeAction> actions = new ArrayList<>();
        for (String title : rewrites.keySet()) {
            // TODO are these all quick fixes?
            actions.addAll(createQuickFix(title, rewrites.get(title)));
        }
        long elapsed = System.currentTimeMillis() - start;
        LOG.info(String.format("...created %d actions in %d ms", actions.size(), elapsed));
        return actions;
    }

    private Map<String, WorkspaceRewrite> overrideInheritedMethods(CompileTask task, File file, long cursor) {
        if (!isBlankLine(task.root(), cursor)) return Collections.emptyMap();
        if (isInMethod(task, cursor)) return Collections.emptyMap();
        MethodTree methodTree = new FindMethodDeclarationAt(task.task).scan(task.root(), cursor);
        if (methodTree != null) return Collections.emptyMap();
        TreeMap<String, WorkspaceRewrite> actions = new TreeMap<String, WorkspaceRewrite>();
        Trees trees = Trees.instance(task.task);
        ClassTree classTree = new FindTypeDeclarationAt(task.task).scan(task.root(), cursor);
        if (classTree == null) return Collections.emptyMap();
        TreePath classPath = trees.getPath(task.root(), classTree);
        Elements elements = task.task.getElements();
        TypeElement classElement = (TypeElement) trees.getElement(classPath);
        for (Element member : elements.getAllMembers(classElement)) {
            if (member.getModifiers().contains(Modifier.FINAL)) continue;
            if (member.getKind() != ElementKind.METHOD) continue;
            ExecutableElement method = (ExecutableElement) member;
            TypeElement methodSource = (TypeElement) member.getEnclosingElement();
            if (methodSource.getQualifiedName().contentEquals("java.lang.Object")) continue;
            if (methodSource.equals(classElement)) continue;
            OverrideInheritedMethod rewrite = new OverrideInheritedMethod(
                    methodSource, method,file, (int) cursor);
            String title = "Override '" + method.getSimpleName() + "' from " + methodSource.getSimpleName();
            actions.put(title, rewrite);
        }
        return actions;
    }

    private boolean isInMethod(CompileTask task, long cursor) {
        MethodTree method = new FindMethodDeclarationAt(task.task).scan(task.root(), cursor);
        return method != null;
    }

    private boolean isBlankLine(CompilationUnitTree root, long cursor) {
        LineMap lines = root.getLineMap();
        long line = lines.getLineNumber(cursor);
        long start = lines.getStartPosition(line);
        CharSequence contents;
        try {
            contents = root.getSourceFile().getCharContent(true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        for (long i = start; i < cursor; i++) {
            if (!Character.isWhitespace(contents.charAt((int) i))) {
                return false;
            }
        }
        return true;
    }

    private List<CodeAction> createQuickFix(String title, WorkspaceRewrite rewrite) {
        Map<File, TextEdit[]> edits = rewrite.rewrite(compiler);
        if (edits == WorkspaceRewrite.CANCELLED) {
            return Collections.emptyList();
        }
        CodeAction a = new CodeAction();
        a.title = title;
        a.workspaceEdit = new WorkspaceEdit();
        for (File file : edits.keySet()) {
            List<TextEdit> editList = new LinkedList<>();
            Collections.addAll(editList, edits.get(file));
            a.workspaceEdit.changes.put(new LocalVirtualFile(file), editList);
        }
        return Collections.singletonList(a);
    }

    private static final Logger LOG = Logger.getLogger("main");
}
