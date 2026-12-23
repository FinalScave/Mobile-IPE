package com.rapid.boot.processor;

import com.rapid.boot.annotation.JSModule;
import com.sun.tools.javac.model.JavacElements;
import com.sun.tools.javac.parser.ParserFactory;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Names;

import java.util.Set;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;

@SupportedAnnotationTypes({
        "com.rapid.boot.annotation.JSModule"
})
@SupportedSourceVersion(SourceVersion.RELEASE_8)
public class JSModuleProcessor extends AbstractProcessor {
    private Filer filer;
    private JavacElements elements;
    private TreeMaker treeMaker;
    private Messager messager;
    private ParserFactory parserFactory;
    private Names names;
    private boolean isProcessed = false;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        messager = processingEnv.getMessager();
        this.filer = processingEnv.getFiler();
        this.elements = (JavacElements) processingEnv.getElementUtils();
        JavacProcessingEnvironment javacProcessingEnvironment = (JavacProcessingEnvironment) processingEnv;
        Context context = javacProcessingEnvironment.getContext();
        this.treeMaker = TreeMaker.instance(context);
        this.parserFactory = ParserFactory.instance(context);
        this.names = Names.instance(context);
        isProcessed = false;
    }

    @Override
    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
        if (isProcessed) {
            return false;
        }
        messager.printMessage(Diagnostic.Kind.NOTE, "processing JSModule");
        Set<? extends Element> moduleElements = roundEnvironment.getElementsAnnotatedWith(JSModule.class);
        for (Element element : moduleElements) {
            TypeElement moduleClass = (TypeElement) element;
            // 不管是kotlin还是Java，统一生成以"_Delegate"结尾的Java代理类
            ModuleDelegateGenerator.generate(moduleClass, filer, names, messager);
        }
        isProcessed = true;
        return true;
    }

    /*private void annotateJSInterfaceMethod(TypeElement moduleClass) {
        JCTree.JCClassDecl classDecl = (JCTree.JCClassDecl) elements.getTree(moduleClass);
        for (JCTree def : classDecl.defs) {

            if (def instanceof JCTree.JCMethodDecl) {
                JCTree.JCMethodDecl methodDecl = (JCTree.JCMethodDecl) def;
                // 只为 public 的方法标注 @android.webkit.JavascriptInterface
                if (!methodDecl.sym.getModifiers().contains(Modifier.PUBLIC)) {
                    continue;
                }
                if (methodDecl.name == names.init) {
                    continue;
                }
                JavacParser parser = parserFactory.newParser(
                        "android.webkit.JavascriptInterface",
                        false, false, false
                );
                JCTree.JCExpression typeSelector = parser.parseExpression();
                JCTree.JCAnnotation annotation = treeMaker.Annotation(typeSelector, List.nil());
                JCTree.JCModifiers newModifiers = treeMaker.Modifiers(methodDecl.mods.flags, List.of(annotation));
                methodDecl.mods = newModifiers;
            }
        }
    }*/

    /*private boolean isKotlinStub(TypeElement moduleClass) {
        java.util.List<? extends AnnotationMirror> annotationMirrors = moduleClass.getAnnotationMirrors();
        for (AnnotationMirror annotationMirror : annotationMirrors) {
            TypeElement element = (TypeElement) annotationMirror.getAnnotationType().asElement();
            if (element.getQualifiedName() == names.fromString("kotlin.Metadata")) {
                return true;
            }
        }
        return false;
    }*/
}
