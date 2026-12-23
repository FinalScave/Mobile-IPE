package studio.java.base.lang.java.util;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import studio.java.base.lang.java.compiler.file.JavaFileStore;

import java.io.File;

public class RangeHelper {
    public static Range range(CompilationUnitTree root, long start, long end) {
        LineMap lines = root.getLineMap();
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        int startIndex = (int) lines.getPosition(startLine, startColumn);
        Position startPos = new Position(startLine - 1, startColumn - 1, startIndex);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        int endIndex = (int) lines.getPosition(endLine, endColumn);
        Position endPos = new Position(endLine - 1, endColumn - 1, endIndex);
        return new Range(startPos, endPos);
    }

    public static Range find(Trees trees, TreePath path, String name) {
        // Find region containing name
        SourcePositions pos = trees.getSourcePositions();
        CompilationUnitTree root = path.getCompilationUnit();
        Tree leaf = path.getLeaf();
        int start = (int) pos.getStartPosition(root, leaf);
        int end = (int) pos.getEndPosition(root, leaf);
        // Adjust start to remove LHS of declarations and member selections
        if (leaf instanceof MemberSelectTree) {
            MemberSelectTree select = (MemberSelectTree) leaf;
            start = (int) pos.getEndPosition(root, select.getExpression());
        } else if (leaf instanceof VariableTree) {
            VariableTree declaration = (VariableTree) leaf;
            start = (int) pos.getEndPosition(root, declaration.getType());
        }
        // If no position, give up
        if (start == -1 || end == -1) {
            return Range.NONE;
        }
        // Find name inside expression
        File file = new File(root.getSourceFile().toUri());
        String contents = JavaFileStore.contents(file);
        String region = contents.substring(start, end);
        start += region.indexOf(name);
        end = start + name.length();
        return RangeHelper.range(root, start, end);
    }
}
