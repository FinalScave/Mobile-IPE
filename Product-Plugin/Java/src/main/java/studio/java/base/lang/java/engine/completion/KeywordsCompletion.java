package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionResult;

import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.StringSearch;

public class KeywordsCompletion extends AbstractCompletion {
    private static final String[] TOP_LEVEL_KEYWORDS = {
            "package", "import", "public", "private", "protected", "abstract",
            "class", "interface", "@interface", "extends", "implements"
    };

    private static final String[] CLASS_BODY_KEYWORDS = {
            "public", "private", "protected", "static", "final", "native",
            "synchronized", "abstract", "default", "class", "interface",
            "void", "boolean", "int", "long", "float", "double", "true", "false", "null"
    };

    private static final String[] METHOD_BODY_KEYWORDS = {
            "new", "assert", "try", "catch", "finally", "throw", "return",
            "break", "case", "continue", "default", "do", "while", "for",
            "switch", "if", "else", "instanceof", "var", "final", "class",
            "void", "boolean", "int", "long", "float", "double", "true", "false", "null"
    };

    public KeywordsCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        String partial = context.partial;
        addKeywords(context.path, partial, result);
    }

    void addKeywords(TreePath path, String partial, CompletionResult list) {
        Tree level = findKeywordLevel(path);
        String[] keywords = {};
        if (level instanceof CompilationUnitTree) {
            keywords = TOP_LEVEL_KEYWORDS;
        } else if (level instanceof ClassTree) {
            keywords = CLASS_BODY_KEYWORDS;
        } else if (level instanceof MethodTree) {
            keywords = METHOD_BODY_KEYWORDS;
        }
        for (String k : keywords) {
            if (StringSearch.matchesPartialName(k, partial)) {
                list.add(keyword(k));
            }
        }
    }

    private Tree findKeywordLevel(TreePath path) {
        while (path != null) {
            if (path.getLeaf() instanceof MethodTree
                    || path.getLeaf() instanceof ClassTree
                    || path.getLeaf() instanceof CompilationUnitTree) {
                return path.getLeaf();
            }
            path = path.getParentPath();
        }
        throw new RuntimeException("empty path");
    }
}
