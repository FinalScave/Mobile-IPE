package studio.java.base.lang.java.engine.formatting;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.formatting.FormattingProvider;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaFormattingProvider extends JavaProvider implements FormattingProvider {
    private CompilerService compiler;

    public JavaFormattingProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public boolean shouldFormat(String changedText) {
        return false;
    }

    @Override
    public List<TextEdit> formatting(DocumentRange documentRange, CancellationToken token) {
        this.compiler = context.compiler();
        File file = ((LocalVirtualFile) documentRange.virtualFile).getPhysicalFile();

        Range range = documentRange.range;
        if (range.end == null) {
            return formatCursor(file, range.start);
        } else {
            return formatRange(file, range);
        }
    }

    private List<TextEdit> formatCursor(File file, Position position) {
        try (CompileTask task = compiler.compile(file)) {
            CompilationUnitTree root = task.root();
            long cursor = root.getLineMap().getPosition(position.line + 1, position.character - 1);
            TreePath path = new FindStatementAt(task).scan(root, cursor);
            int depth = getDepth(path);
            if (depth < 1) {
                return null;
            }
            int indent = depth * 4;
            List<TextEdit> edits = new ArrayList<>();
            new FormatEditScanner(task, root, indent).scan(path.getLeaf(), edits);
            return edits;
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<TextEdit> formatRange(File file, Range range) {
        return null;
    }

    private int getDepth(TreePath path) {
        int depth = -2;
        while (path != null) {
            if (path.getLeaf().getKind() != Tree.Kind.BLOCK) {
                depth++;
            }
            path = path.getParentPath();
        }
        return depth;
    }
}
