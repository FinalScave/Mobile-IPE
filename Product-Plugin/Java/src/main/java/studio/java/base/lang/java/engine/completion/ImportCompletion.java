package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionResult;

import java.util.HashSet;
import java.util.Set;

import studio.java.base.lang.java.compiler.CompilerService;

public class ImportCompletion extends AbstractCompletion {

    public ImportCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        String path = qualifiedPartialIdentifier(context.contents, context.position.index);
        Set<String> names = new HashSet<>();
        CompletionResult list = new CompletionResult();
        for (String className : compiler.publicTopLevelTypes()) {
            if (className.startsWith(path)) {
                int start = path.lastIndexOf('.');
                int end = className.indexOf('.', path.length());
                if (end == -1) end = className.length();
                String segment = className.substring(start + 1, end);
                if (names.contains(segment)) continue;
                names.add(segment);
                boolean isClass = (end == path.length());
                if (isClass) {
                    list.add(classItem(className));
                } else {
                    list.add(packageItem(segment));
                }
            }
        }
    }

    private String qualifiedPartialIdentifier(String contents, int end) {
        int start = end;
        while (start > 0 && isQualifiedIdentifierChar(contents.charAt(start - 1))) {
            start--;
        }
        return contents.substring(start, end);
    }

    private boolean isQualifiedIdentifierChar(char c) {
        return c == '.' || Character.isJavaIdentifierPart(c);
    }

    private CompletionItem classItem(String className) {
        CompletionItem i = new CompletionItem();
        i.label = simpleName(className).toString();
        i.kind = CompletionItemKind.Class;
        i.detail = className;
        i.insertText = i.label;
        return i;
    }
}
