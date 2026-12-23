package studio.java.base.lang.groovy.engine;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionResult;

public class GroovyCompletionProvider implements CompletionProvider {
    private final static String[] keywords = {
            "package", "import", "class", "enum", "trait", "extends", "implements",
            "for", "in", "do", "while", "continue", "break", "goto",
            "if", "else", "switch", "case", "default", "return",
            "try", "catch", "finally", "as", "assert", "new", "instanceof",
            "const", "def", "throw", "throws", "true", "false", "null", "super", "this"
    };
    private final static String[] methods = {
            "targetCompatibility", "sourceCompatibility",
            "implementation", "compileOnly", "api", "compile", "project",
            "fileTree"
    };
    private final static String[] names = {
            "dir", "include", "path"
    };

    @Override
    public void complete(CompletionParams params, CompletionResult result, CancellationToken token) {
        String partial = params.partial;
        for (String keyword : keywords) {
            if (keyword.toLowerCase().startsWith(partial.toLowerCase())) {
                CompletionItem item = new CompletionItem();
                item.label = keyword;
                item.insertText = keyword;
                item.detail = "Keyword";
                item.kind = CompletionItemKind.Keyword;
                result.add(item);
            }
        }
        for (String method : methods) {
            if (method.toLowerCase().startsWith(partial.toLowerCase())) {
                CompletionItem item = new CompletionItem();
                item.label = method;
                item.insertText = method;
                item.detail = "Method";
                item.kind = CompletionItemKind.Method;
                result.add(item);
            }
        }
        for (String name : names) {
            if (name.toLowerCase().startsWith(partial.toLowerCase())) {
                CompletionItem item = new CompletionItem();
                item.label = name;
                item.insertText = name;
                item.detail = "Param";
                item.kind = CompletionItemKind.Field;
                result.add(item);
            }
        }
    }

    @Override
    public void resolve(CompletionItem item) {

    }
}
