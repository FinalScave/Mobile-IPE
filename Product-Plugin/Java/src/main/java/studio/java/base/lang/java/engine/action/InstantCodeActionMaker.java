package studio.java.base.lang.java.engine.action;

import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.impl.AddJavaDocForClass;
import studio.java.base.lang.java.engine.rewrite.impl.AddJavaDocForField;
import studio.java.base.lang.java.engine.rewrite.impl.AddJavaDocForMethod;
import studio.java.base.lang.java.engine.rewrite.impl.GenerateGetterForField;
import studio.java.base.lang.java.engine.rewrite.impl.GenerateSetterForField;

import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.NestingKind;
import org.openjdk.source.tree.Tree;
import org.openjdk.tools.javac.tree.JCTree;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class InstantCodeActionMaker extends CodeActionMaker {

    public InstantCodeActionMaker(CompilerService compiler) {
        super(compiler);
    }

    public List<CodeAction> codeActions(DocumentRange documentRange) {
        File file = ((LocalVirtualFile) documentRange.virtualFile).getPhysicalFile();
        List<CodeAction> actions = new ArrayList<>();
        try (CompileTask task = compiler.compile(file)) {
            scanCodeActions(task, file, documentRange.range.start, actions);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return actions;
    }

    private void scanCodeActions(CompileTask task, File file, Position position, List<CodeAction> actions) {
        Tree tree = new FindInstantActionableAt(task.task).scan(task.root(), position);
        if (tree == null) {
            return;
        }
       if (tree instanceof JCTree.JCClassDecl) {
            JCTree.JCClassDecl classDecl = (JCTree.JCClassDecl) tree;
            if (classDecl.sym.getNestingKind() != NestingKind.ANONYMOUS) {
                String title = "Add javadoc for '" + classDecl.getSimpleName() + "'";
                AddJavaDocForClass addJavaDocForClass = new AddJavaDocForClass(task, classDecl);
                actions.add(createAction(title, file, addJavaDocForClass));
            }
        } else if (tree instanceof JCTree.JCVariableDecl) {
            JCTree.JCVariableDecl variableDecl = (JCTree.JCVariableDecl) tree;
            if (!variableDecl.sym.isLocal()) {
                String getterTitle = "Generate getter for '" + variableDecl.getName() + "'";
                GenerateGetterForField generateGetterForField = new GenerateGetterForField(task, variableDecl);
                actions.add(createAction(getterTitle, file, generateGetterForField));

                if (!variableDecl.sym.getModifiers().contains(Modifier.FINAL)) {
                    String setterTitle = "Generate setter for '" + variableDecl.getName() + "'";
                    GenerateSetterForField generateSetterForField = new GenerateSetterForField(task, variableDecl);
                    actions.add(createAction(setterTitle, file, generateSetterForField));
                }

                String javadocTitle = "Add javadoc for '" + variableDecl.getName() + "'";
                AddJavaDocForField addJavaDocForField = new AddJavaDocForField(task, variableDecl);
                actions.add(createAction(javadocTitle, file, addJavaDocForField));
            }
        } else if (tree instanceof JCTree.JCMethodDecl) {
            JCTree.JCMethodDecl methodDecl = (JCTree.JCMethodDecl) tree;
            String title = "Add javadoc for '" + methodDecl.getName() + "'";
            AddJavaDocForMethod addJavaDocForMethod = new AddJavaDocForMethod(task, methodDecl);
            actions.add(createAction(title, file, addJavaDocForMethod));
        }
    }
}