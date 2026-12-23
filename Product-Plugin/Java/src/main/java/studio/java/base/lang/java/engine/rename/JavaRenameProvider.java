package studio.java.base.lang.java.engine.rename;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;
import com.rapid.api.lang.engine.rename.RenameProvider;
import com.rapid.api.lang.engine.rename.RenameDetail;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Arrays;
import java.util.Map;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.impl.RenameField;
import studio.java.base.lang.java.engine.rewrite.impl.RenameMethod;
import studio.java.base.lang.java.engine.rewrite.impl.RenameVariable;
import studio.java.base.lang.java.util.find.FindHelper;
import studio.java.base.lang.java.util.find.FindNameAt;

public class JavaRenameProvider extends JavaProvider implements RenameProvider {
    private CompilerService compiler;

    public JavaRenameProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public RenameDetail prepareRename(DocumentPosition documentPosition, CancellationToken token) {
        if (!isLocalFile(documentPosition.virtualFile)) {
            return null;
        }
        this.compiler = context.compiler();

        File file = ((LocalVirtualFile) documentPosition.virtualFile).getPhysicalFile();
        return prepareRename(file, documentPosition.position.line, documentPosition.position.character);
    }

    @Override
    public boolean isValidName(String text) {
        return Character.isJavaIdentifierPart(text.charAt(0));
    }

    @Override
    public WorkspaceEdit rename(DocumentRange documentRange, String newName, CancellationToken token) {
        File file = ((LocalVirtualFile) documentRange.virtualFile).getPhysicalFile();
        int line = documentRange.range.start.line;
        int column = documentRange.range.start.character;

        WorkspaceRewrite rw = createRewrite(file, line, column, newName);
        if (rw == null) {
            return null;
        }
        WorkspaceEdit response = new WorkspaceEdit();
        Map<File, TextEdit[]> map = rw.rewrite(compiler);
        for (Map.Entry<File, TextEdit[]> entry : map.entrySet()) {
            response.changes.put(
                    new LocalVirtualFile(entry.getKey()),
                    Arrays.asList(entry.getValue())
            );
        }
        return response;
    }

    public RenameDetail prepareRename(File file, int line, int column) {
        try (CompileTask task = compiler.compile(file)) {
            LineMap lines = task.root().getLineMap();
            long cursor = lines.getPosition(line + 1, column + 1);
            TreePath path = new FindNameAt(task).scan(task.root(), cursor);
            if (path == null) {
                return null;
            }
            Element el = Trees.instance(task.task).getElement(path);
            if (el == null) {
                return null;
            }
            if (!canRename(el)) {
                return null;
            }
            if (!canFindSource(el)) {
                return null;
            }
            RenameDetail response = new RenameDetail();
            response.range = FindHelper.location(task, path).range;
            response.placeholder = el.getSimpleName().toString();
            return response;
        }
    }

    private boolean canRename(Element rename) {
        switch (rename.getKind()) {
            case METHOD:
            case FIELD:
            case LOCAL_VARIABLE:
            case PARAMETER:
            case EXCEPTION_PARAMETER:
                return true;
            default:
                // TODO rename other types
                return false;
        }
    }

    private boolean canFindSource(Element rename) {
        TypeElement typeElement = FindHelper.findEnclosingClass(rename);
        if (typeElement == null) {
            return false;
        }
        return FindHelper.findSourceFile(typeElement) != null;
    }

    private WorkspaceRewrite createRewrite(File file, int line, int column, String newName) {
        try (CompileTask task = compiler.compile(file)) {
            LineMap lines = task.root().getLineMap();
            long position = lines.getPosition(line + 1, column + 1);
            TreePath path = new FindNameAt(task).scan(task.root(), position);
            if (path == null) return null;
            Element el = Trees.instance(task.task).getElement(path);
            switch (el.getKind()) {
                case METHOD:
                    return renameMethod(task, (ExecutableElement) el, newName);
                case FIELD:
                    return renameField(task, (VariableElement) el, newName);
                case LOCAL_VARIABLE:
                case PARAMETER:
                case EXCEPTION_PARAMETER:
                    return renameVariable(task, (VariableElement) el, newName);
                default:
                    return null;
            }
        }
    }

    private RenameMethod renameMethod(CompileTask task, ExecutableElement method, String newName) {
        TypeElement parent = (TypeElement) method.getEnclosingElement();
        String className = parent.getQualifiedName().toString();
        String methodName = method.getSimpleName().toString();
        String[] erasedParameterTypes = new String[method.getParameters().size()];
        for (int i = 0; i < erasedParameterTypes.length; i++) {
            TypeMirror type = method.getParameters().get(i).asType();
            erasedParameterTypes[i] = task.task.getTypes().erasure(type).toString();
        }
        return new RenameMethod(className, methodName, erasedParameterTypes, newName);
    }

    private RenameField renameField(CompileTask task, VariableElement field, String newName) {
        TypeElement parent = (TypeElement) field.getEnclosingElement();
        String className = parent.getQualifiedName().toString();
        String fieldName = field.getSimpleName().toString();
        return new RenameField(className, fieldName, newName);
    }

    private RenameVariable renameVariable(CompileTask task, VariableElement variable, String newName) {
        Trees trees = Trees.instance(task.task);
        TreePath path = trees.getPath(variable);
        File file = new File(path.getCompilationUnit().getSourceFile().toUri());
        long position = trees.getSourcePositions().getStartPosition(path.getCompilationUnit(), path.getLeaf());
        return new RenameVariable(file, (int) position, newName);
    }
}
