package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionResult;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.Tree;

import java.io.File;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.file.JavaFileStore;

public class TopLevelSnippetCompletion extends AbstractCompletion {

    public TopLevelSnippetCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        CompileTask task = context.task;
        CompilationUnitTree root = task.root();
        File file = new File(root.getSourceFile().toUri());
        if (!hasTypeDeclaration(root)) {
            result.add(classSnippet(file));
            if (root.getPackageName() == null) {
                result.add(packageSnippet(file));
            }
        }
    }

    private boolean hasTypeDeclaration(CompilationUnitTree root) {
        for (Tree tree : root.getTypeDecls()) {
            if (tree.getKind() != Tree.Kind.ERRONEOUS) {
                return true;
            }
        }
        return false;
    }

    private CompletionItem packageSnippet(File file) {
        String name = JavaFileStore.suggestedPackageName(file);
        return snippetItem("package " + name, "package " + name + ";\n\n");
    }

    private CompletionItem classSnippet(File file) {
        String name = file.getName();
        name = name.substring(0, name.length() - ".java".length());
        return snippetItem("class " + name, "class " + name + " {\n\t$0\n}");
    }
}
