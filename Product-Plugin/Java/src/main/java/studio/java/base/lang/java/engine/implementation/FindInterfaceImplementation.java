package studio.java.base.lang.java.engine.implementation;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import java.util.List;

import studio.java.base.lang.java.util.find.FindHelper;

public class FindInterfaceImplementation extends TreePathScanner<Void, List<ClassTree>> {

    final TypeElement source;
    final Trees trees;

    public FindInterfaceImplementation(TypeElement source, Trees trees) {
        this.source = source;
        this.trees = trees;
    }

    @Override
    public Void visitClass(ClassTree classTree, List<ClassTree> classTrees) {
        Element el = trees.getElement(getCurrentPath());
        if (el instanceof TypeElement) {
            if (FindHelper.isImplOfInterface((TypeElement) el, source)) {
                classTrees.add(classTree);
            }
        }
        return super.visitClass(classTree, classTrees);
    }
}
