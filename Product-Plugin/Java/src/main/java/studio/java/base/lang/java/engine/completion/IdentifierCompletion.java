package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.util.function.Predicate;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ImportTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.Scope;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;
import org.openjdk.tools.javac.tree.JCTree;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.find.FindHelper;
import studio.java.base.lang.java.util.StringSearch;

public class IdentifierCompletion extends AbstractCompletion {
    private Trees trees;
    private CancellationToken token;

    public IdentifierCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        this.token = token;

        String partial = context.partial;
        TreePath path = context.path;
        CompileTask task = context.task;
        boolean endsWithParen = context.endsWithParen;
        trees = Trees.instance(task.task);
        Tree parentTree = path.getParentPath().getLeaf();
        // 如果当前最小语法树处于注解，则只补全类名
        if (parentTree.getKind() == Tree.Kind.ANNOTATION) {
            JCTree.JCAnnotation annotation = (JCTree.JCAnnotation) parentTree;
            if (annotation.args == null || annotation.args.isEmpty()) {
                addClassNames(path.getCompilationUnit(), partial, result);
                return;
            }
        }

        completeUsingScope(task, path, partial, endsWithParen, result);
        addKeywordSnippet("fori", partial, "for(int ${1:i} = 0;$1 < ${2:};$1++) {\n    $0\n}", result);
        addKeywordSnippet("foreach", partial, "for(${1:type} ${2:name} : ${3:target}) {\n    $0\n}", result);
        addKeywordSnippet("sout", partial, "System.out.println($0);", result);
        addKeywordSnippet("souf", partial, "System.out.printf(\"$0\", );", result);
        addStaticImports(task, path.getCompilationUnit(), partial, endsWithParen, result);
        if (partial.length() > 0 && Character.isUpperCase(partial.charAt(0))) {
            addClassNames(path.getCompilationUnit(), partial, result);
        }
        new KeywordsCompletion(compiler).complete(context, result, token);
    }

    private void completeUsingScope(CompileTask task, TreePath path,
                                    String partial, boolean endsWithParen, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        Trees trees = Trees.instance(task.task);
        Types types = task.task.getTypes();
        boolean addParen = !endsWithParen;
        boolean override = false;
        TreePath parentPath = path.getParentPath();
        Tree leaf = parentPath.getLeaf();
        Tree.Kind kind = leaf.getKind();
        if (kind == Tree.Kind.VARIABLE) {
            JCTree.JCVariableDecl variableDecl = (JCTree.JCVariableDecl) leaf;
            if (variableDecl.name.contentEquals("<error>")) {
                kind = parentPath.getParentPath().getLeaf().getKind();
                override = (kind == Tree.Kind.CLASS);
            }
        }
        TypeElement thisClass = null;
        TreePath classPath = FindHelper.findEnclosingClass(path);
        if (classPath != null) {
            thisClass = (TypeElement) trees.getElement(classPath);
        }
        try {
            Scope scope = trees.getScope(path);
            Predicate<CharSequence> filter = name -> StringSearch.matchesPartialName(name, partial);
            for (Element member : ScopeHelper.scopeMembers(task, scope, filter)) {
                if (member.getKind() == ElementKind.METHOD) {
                    CompletionItem item;
                    if (override
                            && !member.getModifiers().contains(Modifier.STATIC)
                            && thisClass != null) {
                        DeclaredType declaredType = (DeclaredType) thisClass.asType();
                        ExecutableType parameterizedType = (ExecutableType) types.asMemberOf(declaredType, member);
                        item = method(task, (ExecutableElement) member, parameterizedType, path);
                    } else {
                        item = method((ExecutableElement) member, addParen);
                    }
                    result.add(item);
                } else {
                    result.add(item(task, member));
                }
            }
        } catch (Throwable ignore) {
        }
    }

    private void addClassNames(CompilationUnitTree root, String partial, CompletionResult list) {
        if (token.isCancellationRequested) {
            return;
        }
        String packageName = Objects.toString(root.getPackageName(), "");
        Set<String> uniques = new HashSet<>();
        int previousSize = list.size();
        /*for (String className : compiler.packagePrivateTopLevelTypes(packageName)) {
            if (!StringSearch.matchesPartialName(className, partial)) continue;
            list.items.add(classItem(className));
            uniques.add(className);
        }*/
        for (String className : compiler.publicTopLevelTypes()) {
            if (!StringSearch.matchesPartialName(simpleName(className), partial)) continue;
            if (uniques.contains(className)) continue;
            list.add(classItem(root, className, packageName));
            uniques.add(className);
        }
    }

    private void addStaticImports(CompileTask task, CompilationUnitTree root,
                                  String partial, boolean endsWithParen, CompletionResult list) {
        if (token.isCancellationRequested) {
            return;
        }
        Trees trees = Trees.instance(task.task);
        for (ImportTree i : root.getImports()) {
            if (!i.isStatic()) continue;
            MemberSelectTree id = (MemberSelectTree) i.getQualifiedIdentifier();
            if (!importMatchesPartial(id.getIdentifier(), partial)) continue;
            TreePath path = trees.getPath(root, id.getExpression());
            TypeElement type = (TypeElement) trees.getElement(path);
            for (Element member : type.getEnclosedElements()) {
                if (!member.getModifiers().contains(Modifier.STATIC)) continue;
                if (!memberMatchesImport(id.getIdentifier(), member)) continue;
                if (!StringSearch.matchesPartialName(member.getSimpleName(), partial)) continue;
                if (member.getKind() == ElementKind.METHOD) {
                    list.add(method((ExecutableElement) member, !endsWithParen));
                } else {
                    list.add(item(task, member));
                }
            }
        }
    }

    private boolean importMatchesPartial(Name staticImport, String partial) {
        return staticImport.contentEquals("*") || StringSearch.matchesPartialName(staticImport, partial);
    }

    private boolean memberMatchesImport(Name staticImport, Element member) {
        return staticImport.contentEquals("*") || staticImport.contentEquals(member.getSimpleName());
    }

    private void addKeywordSnippet(String name, String partial, String content, CompletionResult result) {
        if (!StringSearch.matchesPartialName(name, partial)) {
            return;
        }
        CompletionItem item = new CompletionItem();
        item.label = name;
        item.detail = "Snippet";
        item.insertText = content;
        item.kind = CompletionItemKind.Snippet;
        result.add(item);
    }

    private CompletionItem classItem(CompilationUnitTree root, String className, String curPackageName) {
        CompletionItem i = new CompletionItem();
        i.label = simpleName(className).toString();
        i.kind = CompletionItemKind.Class;
        i.detail = className;
        i.insertText = i.label;
        int pos = getImportPosition(root, className);
        if (pos != -1) {
            //防止同包名下冗余导包
            if (curPackageName != null && className.contains(".")) {
                String packageName = className.substring(0, className.lastIndexOf("."));
                if (!curPackageName.equals(packageName)) {
                    List<TextEdit> edits = new ArrayList<>();
                    TextEdit edit = new TextEdit();
                    Position position = new Position(-1, -1, pos);
                    edit.range = new Range(position, null);
                    edit.newText = "import " + className + ";\n";
                    edits.add(edit);
                    i.additionalTextEdits = edits;
                }
            }
        }
        return i;
    }

    private int getImportPosition(CompilationUnitTree root, String className) {
        String packageName = className.substring(0, className.lastIndexOf("."));
        if (packageName.equals("java.lang")) {
            return -1;
        }
        List<? extends ImportTree> imports = root.getImports();
        if (imports.size() == 0) {
            int endPos = (int) trees.getSourcePositions().getEndPosition(root, root.getPackage());
            return endPos;
        }
        int pos = -1;
        for (ImportTree imp : imports) {
            String name = imp.getQualifiedIdentifier().toString();
            if (name.equals(className)) {
                return -1;
            }
            // if the import is a wildcard, lets check if they're on the same package
            if (name.endsWith("*")) {
                String first = name.substring(0, name.lastIndexOf("."));
                String end = className.substring(0, className.lastIndexOf("."));
                if (first.equals(end)) {
                    return -1;
                }
            }
            pos = ((JCTree.JCImport) imp).pos;
        }
        return pos;
    }
}
