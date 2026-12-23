package com.rapid.boot.processor;

import com.rapid.boot.annotation.CommandRegistry;
import com.rapid.boot.annotation.CommandRegistryOwner;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeSpec;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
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
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;

@SupportedSourceVersion(SourceVersion.RELEASE_7)
@SupportedAnnotationTypes({"com.rapid.boot.annotation.CommandRegistry", "com.rapid.boot.annotation.CommandRegistryOwner"})
public class CommandRegistryProcessor extends AbstractProcessor {
    private Messager messager;
    private Filer filer;
    private boolean processed;
    private String entryClassName, entryMethodName;
    private Set<String> commandClasses = new HashSet<>();

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.messager = processingEnv.getMessager();
        this.filer = processingEnv.getFiler();
    }

    @Override
    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
        if (this.processed) {
            return false;
        } else {
            Set<? extends Element> ownerElements = roundEnvironment.getElementsAnnotatedWith(CommandRegistryOwner.class);
            if (ownerElements.size() > 1) {
                for (Element element : ownerElements) {
                    messager.printMessage(
                            Diagnostic.Kind.ERROR,
                            "CommandRegistryOwner can only exist in one class",
                            element
                    );
                }
                return false;
            } else if (ownerElements.isEmpty()) {
                messager.printMessage(
                        Diagnostic.Kind.ERROR,
                        "cannot find 'CommandRegistryOwner' annotated on any class"
                );
                return false;
            }
            TypeElement ownerClass = (TypeElement) ownerElements.iterator().next();
            CommandRegistryOwner annotation = ownerClass.getAnnotation(CommandRegistryOwner.class);
            entryClassName = annotation.entryClass();
            entryMethodName = annotation.entryMethod();

            Set<? extends Element> elements = roundEnvironment.getElementsAnnotatedWith(CommandRegistry.class);
            for (Element element : elements) {
                TypeElement enclosingClass = getTopClass(element);
                // 不处理kotlin Companion
                if ("Companion".contentEquals(enclosingClass.getSimpleName())) {
                    continue;
                }
                messager.printMessage(
                        Diagnostic.Kind.NOTE,
                        "Process command: " + enclosingClass.getQualifiedName() + "." + element.getSimpleName()
                );
                generateCommandClass(enclosingClass, (ExecutableElement) element);
            }
            generateEntryClass();
            this.processed = true;
            return true;
        }
    }

    private void generateCommandClass(TypeElement enclosingClass, ExecutableElement element) {
        if (!checkError(element)) {
            return;
        }
        CommandRegistry annotation = element.getAnnotation(CommandRegistry.class);
        MethodSpec.Builder getIdMethod = MethodSpec.methodBuilder("getId")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(Override.class)
                .returns(String.class)
                .addStatement("return $S", annotation.id());
        MethodSpec.Builder getGroupMethod = MethodSpec.methodBuilder("getGroup")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(Override.class)
                .returns(String.class)
                .addStatement("return $S", annotation.group());
        MethodSpec.Builder getDisplayNameMethod = MethodSpec.methodBuilder("getDisplayName")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(Override.class)
                .returns(String.class);
        if ("".equals(annotation.displayNameEn())) {
            getDisplayNameMethod.addStatement("return $S", annotation.displayName());
        } else {
            getDisplayNameMethod.addStatement("return com.rapid.util.android.LocaleUtils.isChinese() ? $S : $S",
                    annotation.displayName(), annotation.displayNameEn());
        }
        final String argName = "args";
        MethodSpec.Builder executeMethod = MethodSpec.methodBuilder("execute")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(Override.class)
                .returns(Object.class)
                .addParameter(ClassName.get("com.rapid.api.framework.common.command", "Arguments"), argName);
        if (element.getReturnType().getKind() == TypeKind.VOID) {
            if (element.getParameters().isEmpty()) {
                executeMethod.addStatement("$T.$L()", enclosingClass, element.getSimpleName());
            } else {
                executeMethod.addStatement("$T.$L($L)", enclosingClass, element.getSimpleName(), argName);
            }
            executeMethod.addStatement("return null");
        } else {
            if (element.getParameters().isEmpty()) {
                executeMethod.addStatement("return $T.$L()", enclosingClass, element.getSimpleName());
            } else {
                executeMethod.addStatement("return $T.$L($L)", enclosingClass, element.getSimpleName(), argName);
            }
        }
        // 写出到文件
        String packageName = getPackage(enclosingClass).getQualifiedName().toString();
        String className = capitalize(element.getSimpleName().toString()) + "Command";
        TypeSpec typeSpec = TypeSpec.classBuilder(className)
                .addSuperinterface(ClassName.get("com.rapid.api.framework.common.command", "Command"))
                .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                .addMethod(getIdMethod.build())
                .addMethod(getGroupMethod.build())
                .addMethod(getDisplayNameMethod.build())
                .addMethod(executeMethod.build())
                .build();
        JavaFile file = JavaFile.builder(packageName, typeSpec).build();
        try {
            file.writeTo(filer);
            commandClasses.add(packageName + "." + className);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void generateEntryClass() {
        String argName = "commands";
        MethodSpec.Builder entryMethod = MethodSpec.methodBuilder(entryMethodName)
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                .addParameter(getClassName("com.rapid.api.framework.common.command.CommandService"), argName);
        for (String commandClass : commandClasses) {
            entryMethod.addStatement("$L.add(new $L())", argName, commandClass);
        }
        ClassName className = getClassName(entryClassName);
        TypeSpec typeSpec = TypeSpec.classBuilder(className.simpleName())
                .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                .addMethod(entryMethod.build())
                .build();
        JavaFile file = JavaFile.builder(className.packageName(), typeSpec).build();
        try {
            file.writeTo(filer);
            commandClasses.clear();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private TypeElement getTopClass(Element element) {
        while (element != null) {
            if (element.getKind() == ElementKind.CLASS) {
                return (TypeElement) element;
            }
            element = element.getEnclosingElement();
        }
        return null;
    }

    private PackageElement getPackage(Element element) {
        while (element != null) {
            if (element.getKind() == ElementKind.PACKAGE) {
                return (PackageElement) element;
            }
            element = element.getEnclosingElement();
        }
        return null;
    }

    private boolean checkError(ExecutableElement element) {
        String illegalArgError = "The parameters of the command method can only be empty or must be of type 'Arguments'";
        List<? extends VariableElement> parameters = element.getParameters();
        if (parameters.size() > 1) {
            messager.printMessage(Diagnostic.Kind.ERROR, illegalArgError, element);
            return false;
        }
        if (parameters.size() == 1) {
            VariableElement param1 = parameters.get(0);
            TypeMirror type = param1.asType();
            if (type.getKind() != TypeKind.DECLARED) {
                messager.printMessage(Diagnostic.Kind.ERROR, illegalArgError, param1);
                return false;
            }
            DeclaredType declaredType = (DeclaredType) type;
            TypeElement typeElement = (TypeElement) declaredType.asElement();
            if (!"com.rapid.api.framework.common.command.Arguments".contentEquals(typeElement.getQualifiedName())) {
                messager.printMessage(Diagnostic.Kind.ERROR, illegalArgError, param1);
                return false;
            }
        }
        if (!element.getModifiers().contains(Modifier.STATIC)) {
            messager.printMessage(Diagnostic.Kind.ERROR, "The command method must be static", element);
            return false;
        }
        return true;
    }

    private static ClassName getClassName(String qualifiedName) {
        int index = qualifiedName.lastIndexOf('.');
        String pkg = qualifiedName.substring(0, index);
        String name = qualifiedName.substring(index + 1);
        return ClassName.get(pkg, name);
    }

    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        } else {
            return Character.toUpperCase(str.charAt(0)) + str.substring(1);
        }
    }
}
