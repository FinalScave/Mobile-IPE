package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.spelling.inspection.CamelCasePatternSplitter2;
import com.rapid.api.spelling.inspection.Splitter2;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionResult;

import org.openjdk.javax.lang.model.SourceVersion;
import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.TypeKind;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;

public class VariableNameCompletion extends AbstractCompletion {

    private CancellationToken token;

    public VariableNameCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        this.token = token;

        CompileTask task = context.task;
        TreePath path = context.path;
        Element element = Trees.instance(task.task).getElement(path);
        if (element == null) {
            return;
        }
        TypeMirror type = element.asType();
        if (type == null) {
            return;
        }
        List<String> names = guessVarNames(type);
        if (names.isEmpty()) {
            return;
        }
        for (String name : names) {
            CompletionItem item = new CompletionItem();
            item.label = name;
            item.insertText = name;
            item.kind = CompletionItemKind.Text;
            result.add(item);
        }
    }

    private static List<String> guessVarNames(TypeMirror typeMirror) {
        List<String> list = new ArrayList<>();
        if (typeMirror.getKind() == TypeKind.DECLARED) {
            DeclaredType type = (DeclaredType) typeMirror;
            String typeName = guessNameFromTypeName(simpleName(type.toString()));
            Splitter2 splitter = new CamelCasePatternSplitter2();
            String[] types = splitter.split(simpleName(type.toString()));
            if (types.length != 0) {
                for (int i = 0; i < types.length; i++) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(guessNameFromTypeName(types[i]));
                    if (i + 1 < types.length) {
                        for (int j = i + 1; j < types.length; j++) {
                            sb.append(Character.toUpperCase(types[j].charAt(0)))
                                    .append(types[j].substring(1));
                        }
                    }
                    list.add(sb.toString());
                }
            } else {
                list.add(typeName);
            }

            List<String> typeNames = new ArrayList<>();
            for (TypeMirror typeArgument : type.getTypeArguments()) {
                String s = guessNameFromTypeName(simpleName(typeArgument.toString()));
                if (!s.isEmpty()) {
                    typeNames.add(s);
                }
            }

            if (!typeNames.isEmpty()) {
                StringBuilder stringBuilder = new StringBuilder();
                for (int i = 0; i < typeNames.size(); i++) {
                    String name = typeNames.get(i);
                    if (i == 0) {
                        name = Character.toLowerCase(name.charAt(0)) + name.substring(1);
                    } else {
                        name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
                    }
                    stringBuilder.append(name);
                }
                stringBuilder.append(Character.toUpperCase(typeName.charAt(0)))
                        .append(typeName.substring(1));
                list.add(stringBuilder.toString());
            }
        }
        return list;
    }

    private final static String VOWELS = "aeiouAEIOU";

    private static String guessNameFromTypeName(String name) {
        String lowercase = "" + Character.toLowerCase(name.charAt(0)) + name.substring(1);
        if (!SourceVersion.isName(lowercase)) {
            String uppercase = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            char c = lowercase.charAt(0);
            if (VOWELS.indexOf(c) != -1) {
                return "an" + uppercase;
            }  else {
                return "a" + uppercase;
            }
        }
        return lowercase;
    }
}
