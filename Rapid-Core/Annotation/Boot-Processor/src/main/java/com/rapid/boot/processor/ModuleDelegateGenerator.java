package com.rapid.boot.processor;

import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterSpec;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeVariableName;
import com.sun.tools.javac.util.Names;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;
import javax.tools.Diagnostic;

public class ModuleDelegateGenerator {
    public final static String SUFFIX_DELEGATE = "_Delegate";
    public static void generate(TypeElement moduleClass, Filer filer, Names names, Messager messager) {
        String packageName = getPackageName(moduleClass);
        if (packageName == null) {
            messager.printMessage(Diagnostic.Kind.ERROR,
                    "Cannot get package name of " + moduleClass.getSimpleName());
            return;
        }
        String javaClassName = moduleClass.getSimpleName() + SUFFIX_DELEGATE;
        // 生成代理成员变量
        FieldSpec delegateField = FieldSpec.builder(ClassName.get(moduleClass), "delegate")
                .addModifiers(Modifier.PRIVATE, Modifier.FINAL)
                .build();
        List<MethodSpec> methodSpecs = new ArrayList<>();
        // 生成代理构造方法
        ParameterSpec constructorParam = ParameterSpec.builder(
                ClassName.get("android.content", "Context"), "context")
                .addModifiers(Modifier.FINAL)
                .build();
        MethodSpec constructor = MethodSpec.constructorBuilder()
                .addModifiers(Modifier.PUBLIC)
                .addParameter(constructorParam)
                .addStatement("super(context)")
                .addStatement("this.delegate = new " + moduleClass.getSimpleName() + "(context)")
                .build();
        methodSpecs.add(constructor);
        // 生成方法
        for (Element element : moduleClass.getEnclosedElements()) {
            if (!(element instanceof ExecutableElement)) {
                continue;
            }
            ExecutableElement methEl = (ExecutableElement) element;
            if (names.init == methEl.getSimpleName()) {
                continue;
            }
            if (!methEl.getModifiers().contains(Modifier.PUBLIC)) {
                continue;
            }
            // 把方法签名拷贝一遍
            MethodSpec.Builder methBuilder = MethodSpec.methodBuilder(methEl.getSimpleName().toString());
            methBuilder.addModifiers(methEl.getModifiers());
            for (TypeParameterElement typeParameterElement : methEl.getTypeParameters()) {
                TypeVariable var = (TypeVariable) typeParameterElement.asType();
                methBuilder.addTypeVariable(TypeVariableName.get(var));
            }
            methBuilder.returns(TypeName.get(methEl.getReturnType()));
            methBuilder.varargs(methEl.isVarArgs());
            for (TypeMirror thrownType : methEl.getThrownTypes()) {
                methBuilder.addException(TypeName.get(thrownType));
            }

            StringBuilder callKotlinMethodStat = new StringBuilder();
            if (methEl.getReturnType().getKind() != TypeKind.VOID) {
                callKotlinMethodStat.append("return ");
            }
            callKotlinMethodStat.append("delegate.").append(methEl.getSimpleName()).append("(");
            List<ParameterSpec> parameterSpecs = new ArrayList<>();
            List<? extends VariableElement> parameters = methEl.getParameters();
            for (int i = 0; i < parameters.size(); i++) {
                VariableElement parameter = parameters.get(i);
                parameterSpecs.add(ParameterSpec.get(parameter));
                if (i > 0) {
                    callKotlinMethodStat.append(", ");
                }
                callKotlinMethodStat.append(parameter.getSimpleName());
            }
            callKotlinMethodStat.append(")");
            methBuilder.addParameters(parameterSpecs);
            methBuilder.addStatement(callKotlinMethodStat.toString());
            // 添加 @android.webkit.JavascriptInterface 注解
            AnnotationSpec annotationSpec = AnnotationSpec.builder(
                    ClassName.get("android.webkit", "JavascriptInterface"))
                    .build();
            methBuilder.addAnnotation(annotationSpec);
            methodSpecs.add(methBuilder.build());
        }
        // 写出到文件
        TypeSpec typeSpec = TypeSpec.classBuilder(javaClassName)
                .superclass(ClassName.get("com.rapid.program.impl.js.x5.module", "Module"))
                .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                .addField(delegateField)
                .addMethods(methodSpecs).build();
        JavaFile file = JavaFile.builder(packageName, typeSpec).build();
        try {
            file.writeTo(filer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String getPackageName(TypeElement element) {
        Element enclosingElement = element.getEnclosingElement();
        while (enclosingElement != null) {
            if (enclosingElement instanceof PackageElement) {
                return ((PackageElement) enclosingElement).getQualifiedName().toString();
            }
            enclosingElement = enclosingElement.getEnclosingElement();
        }
        return null;
    }
}
