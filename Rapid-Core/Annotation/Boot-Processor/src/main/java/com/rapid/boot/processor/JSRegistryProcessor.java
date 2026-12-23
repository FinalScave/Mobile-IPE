package com.rapid.boot.processor;

import com.rapid.boot.annotation.JSModule;
import com.rapid.boot.annotation.JSRegistry;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterSpec;
import com.squareup.javapoet.TypeSpec;
import com.sun.tools.javac.api.JavacTrees;
import com.sun.tools.javac.model.JavacElements;
import com.sun.tools.javac.parser.ParserFactory;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Names;

import java.io.IOException;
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
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;

@SupportedAnnotationTypes({
        "com.rapid.boot.annotation.JSRegistry"
})
@SupportedSourceVersion(SourceVersion.RELEASE_8)
public class JSRegistryProcessor extends AbstractProcessor {
    private Filer filer;
    private JavacElements elements;
    private TreeMaker treeMaker;
    private Messager messager;
    private JavacTrees trees;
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
        this.trees = JavacTrees.instance(context);
        this.parserFactory = ParserFactory.instance(context);
        this.names = Names.instance(context);
        isProcessed = false;
    }

    @Override
    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
        if (isProcessed) {
            return false;
        }
        messager.printMessage(Diagnostic.Kind.NOTE, "processing JSRegistry");
        JCTree.JCClassDecl registryClass = findJSRegistryClass(roundEnvironment);
        if (registryClass == null) {
            messager.printMessage(Diagnostic.Kind.WARNING, "Didn't find any JSRegistry class");
            return false;
        }
        JCTree.JCMethodDecl registerMethod = findRegisterMethod(registryClass);
        if (registerMethod == null) {
            messager.printMessage(Diagnostic.Kind.ERROR,
                    "Didn't find method 'register(Context, WebView)' in class '"
                            + registryClass.getSimpleName() + "'");
            return false;
        }
        // 生成JSInterface注册
        Set<? extends Element> moduleElements = roundEnvironment.getElementsAnnotatedWith(JSModule.class);
        ParameterSpec paramContext = ParameterSpec.builder(
                ClassName.get("android.content", "Context"),
                "context",
                Modifier.FINAL
        ).build();
        ParameterSpec paramWebView = ParameterSpec.builder(
                ClassName.get("com.tencent.smtt.sdk", "WebView"),
                "webView",
                Modifier.FINAL
        ).build();
        JSRegistry registry = getJSRegistry(registryClass);
        MethodSpec.Builder methodSpecBuilder = MethodSpec.methodBuilder(registry.methodName())
                .addModifiers(Modifier.STATIC)
                .addParameter(paramContext)
                .addParameter(paramWebView);
        for (Element element : moduleElements) {
            TypeElement moduleClass = (TypeElement) element;
            String moduleClassName = moduleClass.getQualifiedName().toString() + ModuleDelegateGenerator.SUFFIX_DELEGATE;
            methodSpecBuilder.addStatement("webView.addJavascriptInterface(new "
                    + moduleClassName + "(context), \"" + Utils.getModuleName(moduleClass) + "\")");
        }
        // 生成Delegate类并加入到Javac编译环境
        MethodSpec methodSpec = methodSpecBuilder.build();
        String className = getSimpleClassName(registry.className());
        TypeSpec typeSpec = TypeSpec.classBuilder(className)
                .addModifiers(Modifier.FINAL)
                .addMethod(methodSpec)
                .build();
        JavaFile file = JavaFile.builder(getPackageName(registry.className()), typeSpec).build();
        try {
            file.writeTo(filer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        /*// 在JSRegistry类中调用delegate
        if (registerMethod.body.stats == null) {
            registerMethod.body.stats = List.nil();
        }
        JCTree.JCStatement callDelegateStat = makeCallDelegateStat(registryDelegateName);
        JCTree.JCBlock block = treeMaker.Block(0, List.of(callDelegateStat));
        registerMethod.body = block;*/
        isProcessed = true;
        return true;
    }

    private JCTree.JCClassDecl findJSRegistryClass(RoundEnvironment roundEnvironment) {
        Set<? extends Element> elements = roundEnvironment.getElementsAnnotatedWith(JSRegistry.class);
        for (Element element : elements) {
            if (element instanceof TypeElement) {
                return (JCTree.JCClassDecl) trees.getTree(element);
            }
        }
        return null;
    }

    private JSRegistry getJSRegistry(JCTree.JCClassDecl classDecl) {
        return classDecl.sym.getAnnotation(JSRegistry.class);
    }

    private JCTree.JCMethodDecl findRegisterMethod(JCTree.JCClassDecl classDecl) {
        final String NAME_REGISTER = "register";
        // 如果已存在就复用
        for (JCTree def : classDecl.defs) {
            if (def instanceof JCTree.JCMethodDecl) {
                JCTree.JCMethodDecl methodDecl = (JCTree.JCMethodDecl) def;
                if (elements.getName(NAME_REGISTER) == methodDecl.name) {
                    return methodDecl;
                }
            }
        }
        return null;
    }

    private String getPackageName(String fullClassName) {
        int i = fullClassName.lastIndexOf('.');
        return fullClassName.substring(0, i);
    }

    private String getSimpleClassName(String fullClassName) {
        int i = fullClassName.lastIndexOf('.');
        return fullClassName.substring(i + 1);
    }

    /*private JCTree.JCStatement makeCallDelegateStat(String className, String methodName) {
        JCTree.JCIdent delegateIdt = treeMaker.Ident(elements.getName(className));
        JCTree.JCExpression selector = treeMaker.Select(delegateIdt, elements.getName(methodName));
        JCTree.JCIdent contextIdt = treeMaker.Ident(elements.getName("context"));
        JCTree.JCIdent webViewIdt = treeMaker.Ident(elements.getName("webView"));
        JCTree.JCMethodInvocation callExpr = treeMaker.Apply(List.nil(), selector, List.of(contextIdt, webViewIdt));
        return treeMaker.Exec(callExpr);
    }*/
}
