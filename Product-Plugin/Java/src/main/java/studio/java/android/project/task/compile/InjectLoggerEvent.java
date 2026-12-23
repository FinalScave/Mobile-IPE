package studio.java.android.project.task.compile;

import androidx.collection.ArraySet;

import org.openjdk.javax.annotation.processing.SupportedSourceVersion;
import org.openjdk.javax.lang.model.SourceVersion;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TaskEvent;
import org.openjdk.source.util.TaskListener;
import org.openjdk.tools.javac.code.Symbol;
import org.openjdk.tools.javac.code.Type;
import org.openjdk.tools.javac.code.TypeTag;
import org.openjdk.tools.javac.comp.AttrContext;
import org.openjdk.tools.javac.comp.Env;
import studio.java.base.util.EnvUtils;
import org.openjdk.tools.javac.tree.JCTree;
import org.openjdk.tools.javac.tree.TreeMaker;
import org.openjdk.tools.javac.util.Context;
import org.openjdk.tools.javac.util.List;
import org.openjdk.tools.javac.util.Names;

import java.util.Set;

@SupportedSourceVersion(SourceVersion.RELEASE_8)
public class InjectLoggerEvent implements TaskListener {

    private final Context context;
    private TreeMaker treeMaker;
    private Names names;

    public InjectLoggerEvent(Context context) {
        this.context = context;
    }

    private Set<String> injectedClasses = new ArraySet<>();

    @Override
    public void finished(TaskEvent taskEvent) {
        if (taskEvent.getKind() == TaskEvent.Kind.ENTER) {
            this.treeMaker = TreeMaker.instance(context);
            this.names = Names.instance(context);
            Env<AttrContext>[] envs = EnvUtils.getEnvs(context);
            for (Env<AttrContext> env : envs) {
                JCTree.JCClassDecl enclClass = env.enclClass;
                if (injectedClasses.contains(enclClass.sym.className())) {
                    continue;
                }
                if (isActivity(enclClass.sym)) {
                    injectLogger(enclClass);
                    injectedClasses.add(enclClass.sym.className());
                }
            }
        }
    }

    private boolean isActivity(Symbol.ClassSymbol classSymbol) {
        Type superClass = classSymbol.getSuperclass();
        while (superClass != null && superClass.tsym != null) {
            if (superClass.tsym.getQualifiedName() == names.fromString("android.app.Activity")) {
                return true;
            }
            classSymbol = (Symbol.ClassSymbol) superClass.tsym;
            superClass = classSymbol.getSuperclass();
        }
        return false;
    }

    private void injectLogger(JCTree.JCClassDecl classDecl) {
        JCTree.JCMethodDecl onCreate = findOnCreate(classDecl);
        if (onCreate == null) {
            return;
        }
        JCTree.JCStatement logStatement = makeLogStatement();
        if (onCreate.body == null) {
            List<JCTree.JCStatement> statements = List.of(logStatement);
            onCreate.body = treeMaker.Block(onCreate.pos, statements);
        } else {
            List<JCTree.JCStatement> statements = onCreate.body.stats;
            onCreate.body.stats = statements.prepend(logStatement);
        }
    }

    private JCTree.JCStatement makeLogStatement() {
        JCTree.JCFieldAccess method = makeMethodExpr("tdr.util.TDRLogcatReader.onContext");
        JCTree.JCExpression arg1 = treeMaker.Ident(names.fromString("this"));
        JCTree.JCExpression arg2 = treeMaker.Literal(TypeTag.CLASS, "com.qiplat.develop");
        List<JCTree.JCExpression> args = List.of(arg1, arg2);
        JCTree.JCMethodInvocation invocation = treeMaker.Apply(null, method, args);
        return treeMaker.Exec(invocation);
    }

    private JCTree.JCFieldAccess makeMethodExpr(String className) {
        String[] strings = className.split("\\.");
        JCTree.JCExpression expression = null;
        for (String string : strings) {
            if (expression == null) {
                expression = treeMaker.Ident(names.fromString(string));
            } else {
                expression = treeMaker.Select(expression, names.fromString(string));
            }
        }
        return (JCTree.JCFieldAccess) expression;
    }

    private JCTree.JCMethodDecl findOnCreate(JCTree.JCClassDecl classDecl) {
        for (JCTree def : classDecl.defs) {
            if (def.getKind() == Tree.Kind.METHOD) {
                JCTree.JCMethodDecl methodDecl = (JCTree.JCMethodDecl) def;
                if (methodDecl.name == names.fromString("onCreate")) {
                    return methodDecl;
                }
            }
        }
        return null;
    }
}
