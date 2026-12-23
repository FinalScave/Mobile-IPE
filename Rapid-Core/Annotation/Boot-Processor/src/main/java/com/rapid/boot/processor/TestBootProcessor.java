package com.rapid.boot.processor;

import com.sun.source.util.Trees;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.model.JavacElements;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeMaker;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;
import java.util.Set;

@SupportedSourceVersion(SourceVersion.RELEASE_7)
@SupportedAnnotationTypes({"com.rapid.framework.annotation.Test"})
public class TestBootProcessor extends AbstractProcessor {
    private Trees trees;
    private JavacElements elements;
    private Types types;
    private Messager messager;
    private Filer filer;
    private TreeMaker maker;
    private boolean processed;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.elements = (JavacElements)processingEnv.getElementUtils();
        this.types = processingEnv.getTypeUtils();
        this.messager = processingEnv.getMessager();
        this.filer = processingEnv.getFiler();
        this.trees = Trees.instance(processingEnv);
        this.maker = TreeMaker.instance(((JavacProcessingEnvironment)processingEnv).getContext());
    }

    @Override
    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
        if (this.processed) {
            return false;
        } else {
            TypeElement testAnno = elements.getTypeElement("com.rapid.framework.annotation.Test");
            Set<? extends Element> elements = roundEnvironment.getElementsAnnotatedWith(testAnno);
            for (Element element : elements) {
                TypeElement enclosingClass = getTopClass(element);
                messager.printMessage(
                        Diagnostic.Kind.NOTE,
                        "Process test class: '" + enclosingClass.getQualifiedName() + "'"
                );
                clearClass(enclosingClass);
            }
            this.processed = true;
            return true;
        }
    }

    private TypeElement getTopClass(Element element) {
        while (element != null) {
            if (element.getKind() == ElementKind.CLASS) {
                return (TypeElement)element;
            }
            element = element.getEnclosingElement();
        }
        return null;
    }

    private void clearClass(TypeElement element) {

    }

    private void clearMethodBody(ExecutableElement element) {

    }

    private JCTree.JCExpression genAccessExpr(String name, int pos) {
        if (name.contains(".")) {
            String[] strings = name.split("\\.");
            JCTree.JCExpression expr = maker.at(pos).Ident(elements.getName(strings[0]));
            for (int i = 1; i < strings.length; i++) {
                expr = maker.at(pos).Select(expr, elements.getName(strings[i]));
            }
            return expr;
        } else {
            JCTree.JCIdent ident = maker.at(pos).Ident(elements.getName(name));
            return ident;
        }
    }
}
