package studio.java.base.lang.java.engine.rewrite.util;

import org.openjdk.javax.lang.model.element.AnnotationMirror;
import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.util.Elements;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class FindMissingOverride extends TreePathScanner<Void, List<TreePath>> {
    private final Trees trees;
    private final Elements elements;
    private final Types types;

    public FindMissingOverride(JavacTask task) {
        this.trees = Trees.instance(task);
        this.elements = task.getElements();
        this.types = task.getTypes();
    }

    @Override
    public Void visitMethod(MethodTree t, List<TreePath> missing) {
        ExecutableElement method = (ExecutableElement) trees.getElement(getCurrentPath());
        List<Element> supers = overrides(method);
        if (!supers.isEmpty() && !hasOverrideAnnotation(method)) {
            Element overridesMethod = supers.get(0);
            Element overridesClass = overridesMethod.getEnclosingElement();
            LOG.info(
                    String.format(
                            "...`%s` has no @Override annotation but overrides `%s.%s`",
                            method, overridesClass, overridesMethod));
            missing.add(getCurrentPath());
        }
        return super.visitMethod(t, null);
    }

    private boolean hasOverrideAnnotation(ExecutableElement method) {
        for (AnnotationMirror ann : method.getAnnotationMirrors()) {
            DeclaredType type = ann.getAnnotationType();
            Element el = type.asElement();
            String name = el.toString();
            if (name.equals("java.lang.Override")) {
                return true;
            }
        }
        return false;
    }

    private List<Element> overrides(ExecutableElement method) {
        List<Element> missing = new ArrayList<Element>();
        TypeElement enclosingClass = (TypeElement) method.getEnclosingElement();
        TypeMirror enclosingType = enclosingClass.asType();
        for (TypeMirror superClass : types.directSupertypes(enclosingType)) {
            TypeElement e = (TypeElement) types.asElement(superClass);
            for (Element other : e.getEnclosedElements()) {
                if (!(other instanceof ExecutableElement)) continue;
                if (elements.overrides(method, (ExecutableElement) other, enclosingClass)) {
                    missing.add(other);
                }
            }
        }
        return missing;
    }

    private static final Logger LOG = Logger.getLogger("main");
}
