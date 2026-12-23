package studio.java.console.project.task.compile;

import studio.java.console.project.JavaConsoleProject;

import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TaskEvent;
import org.openjdk.source.util.TaskListener;
import org.openjdk.tools.javac.comp.AttrContext;
import org.openjdk.tools.javac.comp.Env;
import studio.java.base.util.EnvUtils;
import org.openjdk.tools.javac.tree.JCTree;
import org.openjdk.tools.javac.util.Context;

import java.util.ArrayList;
import java.util.List;

public class FindMainMethodEvent implements TaskListener {
    private Context context;
    private JavaConsoleProject project;
    private List<String> launchClasses = new ArrayList<>();

    public FindMainMethodEvent(Context context, JavaConsoleProject project) {
        this.context = context;
        this.project = project;
    }

    @Override
    public void finished(TaskEvent taskEvent) {
        if (taskEvent.getKind() == TaskEvent.Kind.ANALYZE) {
            Env<AttrContext>[] envs = EnvUtils.getEnvs(context);
            for (Env<AttrContext> env : envs) {
                JCTree.JCClassDecl enclClass = env.enclClass;
                if (hasMainMethod(enclClass)) {
                    addLaunchClass(String.valueOf(enclClass.sym.getQualifiedName()));
                }
            }
        }
    }

    public List<String> getLaunchClasses() {
        return launchClasses;
    }

    private void addLaunchClass(String className) {
        if (launchClasses.contains(className)) {
            return;
        }
        launchClasses.add(className);
    }

    private boolean hasMainMethod(JCTree.JCClassDecl classDecl) {
        if (classDecl.defs == null) {
            return false;
        }
        for (JCTree def : classDecl.defs) {
            if (def.getKind() != Tree.Kind.METHOD) {
                continue;
            }
            JCTree.JCMethodDecl methodDecl = (JCTree.JCMethodDecl) def;
            if (!methodDecl.name.contentEquals("main")) {
                continue;
            }
            JCTree.JCModifiers modifiers = methodDecl.getModifiers();
            if (modifiers.getFlags().contains(Modifier.STATIC)) {
                return true;
            }
        }
        return false;
    }
}
