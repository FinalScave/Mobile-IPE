package studio.java.base.lang.java.engine.completion;

import com.rapid.framework.data.document.Position;

import org.openjdk.source.util.TreePath;

import studio.java.base.lang.java.compiler.CompileTask;

public final class CompletionContext {
    public CompileTask task;
    public TreePath path;
    public String contents;
    public String partial;
    public Position position;
    public boolean endsWithParen;

    public CompletionContext(CompileTask task, TreePath path, String contents, String partial, Position position, boolean endsWithParen) {
        this.task = task;
        this.path = path;
        this.contents = contents;
        this.partial = partial;
        this.position = position;
        this.endsWithParen = endsWithParen;
    }
}
