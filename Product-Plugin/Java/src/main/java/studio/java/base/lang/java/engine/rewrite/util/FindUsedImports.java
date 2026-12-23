package studio.java.base.lang.java.engine.rewrite.util;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.ImportTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class FindUsedImports extends TreePathScanner<Void, Set<String>> {
    private final Trees trees;
    private final Set<String> imports = new HashSet<String>();

    public FindUsedImports(JavacTask task) {
        this.trees = Trees.instance(task);
    }

    @Override
    public Void visitImport(ImportTree t, Set<String> references) {
        if (!t.isStatic()) {
            imports.add(Objects.toString(t.getQualifiedIdentifier(), ""));
        }
        return super.visitImport(t, references);
    }

    @Override
    public Void visitIdentifier(IdentifierTree t, Set<String> references) {
        Element e = trees.getElement(getCurrentPath());
        if (e instanceof TypeElement) {
            TypeElement type = (TypeElement) e;
            String qualifiedName = type.getQualifiedName().toString();
            String packageName = packageName(qualifiedName);
            String starImport = packageName + ".*";
            if (imports.contains(qualifiedName)) {
                references.add(qualifiedName);
            } else if (imports.contains(starImport)) {
                references.add(starImport);
            }
        }
        return null;
    }

    private String packageName(String qualifiedName) {
        int lastDot = qualifiedName.lastIndexOf('.');
        if (lastDot != -1) {
            return qualifiedName.substring(0, lastDot);
        }
        return "";
    }
}
