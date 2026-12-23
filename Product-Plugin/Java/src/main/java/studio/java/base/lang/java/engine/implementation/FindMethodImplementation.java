package studio.java.base.lang.java.engine.implementation;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import java.util.List;

import studio.java.base.lang.java.util.find.FindHelper;

public class FindMethodImplementation extends TreePathScanner<Void, List<MethodTree>> {

    final TypeElement methodParent;
    final ExecutableElement method;
    final Trees trees;

    public FindMethodImplementation(TypeElement methodParent, ExecutableElement method, Trees trees) {
        this.methodParent = methodParent;
        this.method = method;
        this.trees = trees;
    }

    @Override
    public Void visitMethod(MethodTree methodTree, List<MethodTree> methodTrees) {
        Element element = trees.getElement(getCurrentPath());
        TypeElement enclosingElement = (TypeElement) element.getEnclosingElement();
        if (!FindHelper.isImplOfInterface(enclosingElement, methodParent)) {
            return null;
        }
        if (isSameSourceMethod((ExecutableElement) element, method)) {
            methodTrees.add(methodTree);
        }
        return super.visitMethod(methodTree, methodTrees);
    }

    private static boolean isSameSourceMethod(
            ExecutableElement method1, ExecutableElement method2) {
        Name methName1 = method1.getSimpleName();
        Name methName2 = method2.getSimpleName();
        if (!methName1.contentEquals(methName2)) return false;
        List<? extends VariableElement> method1Parameters = method1.getParameters();
        List<? extends VariableElement> method2Parameters = method2.getParameters();
        if (method1Parameters.size() != method2Parameters.size()) return false;
        return true;
    }
}
