package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;

import java.io.File;
import java.util.Collections;
import java.util.logging.Logger;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.JavaCompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.compiler.file.SourceFileObject;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaCompletionProvider extends JavaProvider implements CompletionProvider {
    static Logger LOG = Logger.getLogger("JavaCompletionProvider");
    protected CancellationToken token;
    public JavaCompletionProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public void complete(CompletionParams params, CompletionResult result, CancellationToken token) {
        this.token = token;

        if (token.isCancellationRequested) {
            return;
        }

        File file = ((LocalVirtualFile) params.virtualFile).getPhysicalFile();
        JavaCompilerService compiler = context.compiler();
        try {
            ParseTask task = compiler.parse(file);

            LOG.info("Complete with " + params.partial + "...");
            StringBuilder contents;

            Position position = params.position;
            contents = new PruneMethodBodies(task.task).scan(task.root, (long) position.index);
            int endOfLine = endOfLine(contents, position.index);
            contents.insert(endOfLine, ';');

            compileAndComplete(file, contents.toString(), params, result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void resolve(CompletionItem item) {

    }

    private void compileAndComplete(File file, String contents, CompletionParams params, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        long started = System.currentTimeMillis();

        SourceFileObject source = new SourceFileObject(file, contents, System.currentTimeMillis());
        String partial = params.partial;
        Position position = params.position;
        boolean endsWithParen = endsWithParen(contents, position.index);

        JavaCompilerService compiler = context.compiler();
        try (CompileTask task = compiler.compile(Collections.singleton(source))) {
            LOG.info("...compiled in " + (System.currentTimeMillis() - started) + "ms");
            TreePath path = new FindCompletionsAt(task.task).scan(task.root(), (long) position.index);
            CompletionContext context = new CompletionContext(
                    task, path, contents, partial, position, endsWithParen
            );
            Tree.Kind kind = path.getLeaf().getKind();
            switch (kind) {
                case IDENTIFIER:
                    new IdentifierCompletion(compiler).complete(context, result, token);
                    break;
                case MEMBER_SELECT:
                    new MemberSelectCompletion(compiler).complete(context, result, token);
                    break;
                case MEMBER_REFERENCE:
                    new MemberReferenceCompletion(compiler).complete(context, result, token);
                    break;
                case SWITCH:
                    new SwitchConstantCompletion(compiler).complete(context, result, token);
                    break;
                case IMPORT:
                    new ImportCompletion(compiler).complete(context, result, token);
                    break;
                case VARIABLE:
                    new VariableNameCompletion(compiler).complete(context, result, token);
                    break;
                case STRING_LITERAL:
                    break;
                default:
                    if (Character.isJavaIdentifierPart(params.triggerChar)) {
                        new TopLevelSnippetCompletion(compiler).complete(context, result, token);
                        new KeywordsCompletion(compiler).complete(context, result, token);
                    }
                    break;
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    private int endOfLine(CharSequence contents, int cursor) {
        while (cursor < contents.length()) {
            char c = contents.charAt(cursor);
            if (c == '\r' || c == '\n') break;
            cursor++;
        }
        return cursor;
    }

    private boolean endsWithParen(String contents, int cursor) {
        for (int i = cursor; i < contents.length(); i++) {
            if (!Character.isJavaIdentifierPart(contents.charAt(i))) {
                return contents.charAt(i) == '(';
            }
        }
        return false;
    }
}
