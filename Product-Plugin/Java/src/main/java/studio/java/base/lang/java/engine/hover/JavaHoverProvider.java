package studio.java.base.lang.java.engine.hover;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.hover.HoverProvider;
import com.rapid.api.lang.engine.hover.MarkedString;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.source.doctree.DocCommentTree;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.DocTrees;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.JavaCompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.engine.hover.doc.DocTextScanner;
import studio.java.base.lang.java.engine.hover.doc.SimpleDocScanner;
import studio.java.base.lang.java.util.find.FindHelper;

public class JavaHoverProvider extends JavaProvider implements HoverProvider {
    private static final Logger LOG = Logger.getLogger("JavaHoverProvider");

    public JavaHoverProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public Hover hover(DocumentPosition documentPosition, CancellationToken token) {
        int line = documentPosition.position.line + 1;
        int column = documentPosition.position.character + 1;
        File file = ((LocalVirtualFile) documentPosition.virtualFile).getPhysicalFile();

        try (CompileTask task = context.compiler().compile(file)) {
            long position = task.root().getLineMap().getPosition(line, column);
            Element element = new FindHoverElement(task.task).scan(task.root(), position);
            if (element == null) return null;
            List<MarkedString> list = new ArrayList<>();
            String code = printType(element);
            list.add(new MarkedString("java", code));
            String docs = docs(task, element);
            if (docs != null) {
                list.add(new MarkedString(docs));
            }
            return new Hover(list);
        }
    }

    private String docs(CompileTask task, Element element) {
        JavaCompilerService compiler = context.compiler();
        if (element instanceof TypeElement) {
            TypeElement type = (TypeElement) element;
            File file = FindHelper.findSourceFile(type);
            if (file == null) return null;
            ParseTask parse = compiler.parse(file);
            String className = type.getQualifiedName().toString();
            ClassTree tree = FindHelper.findType(parse, className);
            return docs(parse, tree);
        } else if (element.getKind() == ElementKind.FIELD) {
            VariableElement field = (VariableElement) element;
            TypeElement type = (TypeElement) field.getEnclosingElement();
            File file = FindHelper.findSourceFile(type);
            if (file == null) return null;
            ParseTask parse = compiler.parse(file);
            String className = type.getQualifiedName().toString();
            ClassTree tree = FindHelper.findType(parse, className);
            return docs(parse, tree);
        } else if (element instanceof ExecutableElement) {
            ExecutableElement method = (ExecutableElement) element;
            TypeElement type = (TypeElement) method.getEnclosingElement();
            File file = FindHelper.findSourceFile(type);
            if (file == null) return null;
            ParseTask parse = compiler.parse(file);
            String className = type.getQualifiedName().toString();
            String methodName = method.getSimpleName().toString();
            String[] erasedParameterTypes = FindHelper.erasedParameterTypes(task, method);
            MethodTree tree = FindHelper.findMethod(parse, className, methodName, erasedParameterTypes);
            return docs(parse, tree);
        } else {
            return null;
        }
    }

    private String docs(ParseTask task, Tree tree) {
        if (tree == null) {
            return null;
        }
        TreePath path = Trees.instance(task.task).getPath(task.root, tree);
        DocCommentTree docTree = DocTrees.instance(task.task).getDocCommentTree(path);
        if (docTree == null) return null;
        StringBuilder builder = new StringBuilder("<font color='${commentColor}'>");
        new DocTextScanner().scan(docTree.getFirstSentence(), builder);
        builder.append("</font><br>");
        SimpleDocScanner scanner = new SimpleDocScanner();
        scanner.scan(docTree, builder);
        String text = builder.toString();
        if (text.endsWith("<br>")) {
            text = text.substring(0, text.length() - 4);
        }
        return text;
    }

    private String printType(Element e) {
        if (e instanceof ExecutableElement) {
            ExecutableElement m = (ExecutableElement) e;
            return HtmlTreePrinter.DEFAULT.printMethod(m);
        } else if (e instanceof VariableElement) {
            VariableElement v = (VariableElement) e;
            String result = HtmlTreePrinter.DEFAULT.print(v.asType()) + "&nbsp;";
            result += HtmlPrintHelper.printVariable(v.getSimpleName().toString());
            return result;
        } else if (e instanceof TypeElement) {
            TypeElement t = (TypeElement) e;
            StringJoiner lines = new StringJoiner("\n");
            lines.add(hoverTypeDeclaration(t));
            return lines.toString();
        } else {
            return e.toString();
        }
    }

    private String hoverTypeDeclaration(TypeElement t) {
        StringBuilder result = new StringBuilder();
        result.append("<font color='${keywordColor}'>");
        switch (t.getKind()) {
            case ANNOTATION_TYPE:
                result.append("@interface");
                break;
            case INTERFACE:
                result.append("interface");
                break;
            case CLASS:
                result.append("class");
                break;
            case ENUM:
                result.append("enum");
                break;
            default:
                LOG.warning("Don't know what to call type element " + t);
                result.append("_");
        }
        result.append("</font> ").append(HtmlTreePrinter.DEFAULT.print(t.asType()));
        String superType = t.getSuperclass().toString();
        if (!"Object".equals(superType) && !"none".equals(superType)) {
            result.append("<font color='${keywordColor}'>");
            result.append(" extends ");
            result.append("</font>");
            result.append(HtmlTreePrinter.DEFAULT.print(t.getSuperclass()));
        }
        return result.toString();
    }
}
