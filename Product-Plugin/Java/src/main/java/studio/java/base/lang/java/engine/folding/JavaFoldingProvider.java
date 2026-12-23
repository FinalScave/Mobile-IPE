package studio.java.base.lang.java.engine.folding;

import com.rapid.api.lang.engine.folding.FoldingRange;
import com.rapid.api.lang.engine.folding.FoldingProvider;
import com.rapid.api.lang.engine.folding.FoldingRangeKind;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

import org.openjdk.source.tree.BlockTree;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.ImportTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaFoldingProvider extends JavaProvider implements FoldingProvider {
    public JavaFoldingProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<FoldingRange> foldingRange(VirtualFile virtualFile) {
        File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();
        ParseTask task = context.compiler().parse(file);
        List<TreePath> imports = new ArrayList<>();
        List<TreePath> blocks = new ArrayList<>();
        List<TreePath> comments = new ArrayList<TreePath>();
        class FindFoldingRanges extends TreePathScanner<Void, Void> {
            @Override
            public Void visitClass(ClassTree t, Void __) {
                blocks.add(getCurrentPath());
                return super.visitClass(t, null);
            }

            @Override
            public Void visitBlock(BlockTree t, Void __) {
                blocks.add(getCurrentPath());
                return super.visitBlock(t, null);
            }

            @Override
            public Void visitImport(ImportTree t, Void __) {
                imports.add(getCurrentPath());
                return null;
            }
        }
        new FindFoldingRanges().scan(task.root, null);

        List<FoldingRange> all = new ArrayList<>();

        // Merge import ranges
        if (!imports.isEmpty()) {
            FoldingRange merged = asFoldingRange(task, imports.get(0), FoldingRangeKind.IMPORTS);
            for (TreePath i : imports) {
                FoldingRange range = asFoldingRange(task, i, FoldingRangeKind.IMPORTS);
                if (range.startLine <= merged.endLine + 1) {
                    merged =
                            new FoldingRange(
                                    merged.startLine,
                                    merged.startCharacter,
                                    range.endLine,
                                    range.endCharacter,
                                    FoldingRangeKind.IMPORTS);
                } else {
                    all.add(merged);
                    merged = range;
                }
            }
            all.add(merged);
        }

        // Convert blocks and comments
        for (TreePath t : blocks) {
            all.add(asFoldingRange(task, t, FoldingRangeKind.REGION));
        }
        for (TreePath t : comments) {
            all.add(asFoldingRange(task, t, FoldingRangeKind.COMMENT));
        }

        return all;
    }

    private FoldingRange asFoldingRange(ParseTask task, TreePath t, String kind) {
        Trees trees = Trees.instance(task.task);
        SourcePositions pos = trees.getSourcePositions();
        LineMap lines = t.getCompilationUnit().getLineMap();
        int start = (int) pos.getStartPosition(t.getCompilationUnit(), t.getLeaf());
        int end = (int) pos.getEndPosition(t.getCompilationUnit(), t.getLeaf());

        // If this is a class tree, adjust start position to '{'
        if (t.getLeaf() instanceof ClassTree) {
            CharSequence content;
            try {
                content = t.getCompilationUnit().getSourceFile().getCharContent(true);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            for (int i = start; i < content.length(); i++) {
                if (content.charAt(i) == '{') {
                    start = i;
                    break;
                }
            }
        }

        // Convert offset to 0-based line and character
        int startLine = (int) lines.getLineNumber(start) - 1;
        int startChar = (int) lines.getColumnNumber(start) - 1;
        int endLine = (int) lines.getLineNumber(end) - 1;
        int endChar = (int) lines.getColumnNumber(end) - 1;

        // If this is a block, move end position back one line so we don't fold the '}'
        if (t.getLeaf() instanceof ClassTree || t.getLeaf() instanceof BlockTree) {
            endLine--;
        }

        return new FoldingRange(startLine, startChar, endLine, endChar, kind);
    }
}
