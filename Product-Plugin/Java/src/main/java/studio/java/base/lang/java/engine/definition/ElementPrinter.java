package studio.java.base.lang.java.engine.definition;

import org.openjdk.javax.lang.model.element.AnnotationMirror;
import org.openjdk.javax.lang.model.element.AnnotationValue;
import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ElementVisitor;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.element.PackageElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.TypeParameterElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.TypeKind;
import org.openjdk.javax.lang.model.type.TypeMirror;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ElementPrinter implements ElementVisitor<Void, Void> {
    private StringBuilder builder;
    private int tab;
    private String prefixName;
    private Element target;
    private int currLine;
    private int targetLine;

    public int getTargetLine() {
        return targetLine;
    }

    public String print(Element element, Element target) {
        this.target = target;
        this.builder = new StringBuilder();
        this.tab = 0;
        visit(element, null);
        return builder.toString();
    }

    public String printClass(TypeElement typeElement, Element target) {
        this.target = target;
        this.builder = new StringBuilder();
        this.tab = 0;
        Name packageName = getPackageName(typeElement);
        if (packageName != null) {
            builder.append("package ").append(packageName).append(";");
            println();
            println();
        }
        this.prefixName = getEnclosingClassName(typeElement);
        visitType(typeElement, null);
        return builder.toString();
    }

    private Name getPackageName(Element element) {
        while (element != null) {
            if (element instanceof PackageElement) {
                return ((PackageElement) element).getQualifiedName();
            }
            element = element.getEnclosingElement();
        }
        return null;
    }

    private String getEnclosingClassName(Element element) {
        String name = "";
        element = element.getEnclosingElement();
        while (element != null) {
            if (element instanceof TypeElement) {
                name = element.getSimpleName() + "$" + name;
            }
            element = element.getEnclosingElement();
        }
        return name;
    }

    @Override
    public Void visit(Element element, Void unused) {
        switch (element.getKind()) {
            case PACKAGE:
                visitPackage((PackageElement) element, null);
                break;
            case CLASS:
            case ENUM:
            case INTERFACE:
            case ANNOTATION_TYPE:
                visitType((TypeElement) element, null);
                break;
            case FIELD:
            case PARAMETER:
            case LOCAL_VARIABLE:
            case ENUM_CONSTANT:
                visitVariable((VariableElement) element, null);
                break;
            case METHOD:
            case CONSTRUCTOR:
                visitExecutable((ExecutableElement) element, null);
                break;
            case TYPE_PARAMETER:
                visitTypeParameter((TypeParameterElement) element, null);
                break;
            case OTHER:
                visitUnknown(element, null);
                break;
        }
        return null;
    }

    @Override
    public Void visitPackage(PackageElement packageElement, Void unused) {
        checkLine(packageElement);
        builder.append("package ").append(packageElement.getQualifiedName()).append(";");
        println();
        println();
        List<? extends Element> enclosedElements = packageElement.getEnclosedElements();
        for (Element enclosedElement : enclosedElements) {
            visit(enclosedElement, null);
            println();
        }
        return null;
    }

    @Override
    public Void visitType(TypeElement typeElement, Void unused) {
        checkLine(typeElement);
        List<? extends AnnotationMirror> annotationMirrors = typeElement.getAnnotationMirrors();
        printAnnotations(annotationMirrors, true);
        builder.append("public ");
        switch (typeElement.getKind()) {
            case INTERFACE:
                builder.append("interface");
                break;
            case ENUM:
                builder.append("enum");
                break;
            case ANNOTATION_TYPE:
                builder.append("@interface");
                break;
            default:
                builder.append("class");
                break;
        }
        builder.append(" ");
        builder.append(prefixName);
        builder.append(typeElement.getSimpleName());
        List<? extends TypeParameterElement> typeParameters = typeElement.getTypeParameters();
        if (typeParameters != null && !typeParameters.isEmpty()) {
            builder.append("<");
            for (int i = 0; i < typeParameters.size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                visitTypeParameter(typeParameters.get(i),  null);
            }
            builder.append(">");
        }
        TypeMirror superclass = typeElement.getSuperclass();
        if (superclass != null && superclass.getKind() != TypeKind.NONE) {
            builder.append(" extends ").append(superclass);
        }
        List<? extends TypeMirror> interfaces = typeElement.getInterfaces();
        if (interfaces != null && interfaces.size() > 0) {
            println();
            builder.append("\t\t");
            builder.append(" implements ");
            for (int i = 0; i < interfaces.size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(interfaces.get(i));
            }
        }
        builder.append(" {");
        println();
        tab++;
        List<? extends Element> enclosedElements = typeElement.getEnclosedElements();
        for (int i = 0; i < enclosedElements.size(); i++) {
            Element enclosedElement = enclosedElements.get(i);
            printTab();
            visit(enclosedElement);
            println();
            println();
        }
        tab--;
        printTab();
        builder.append("}");
        println();
        return null;
    }

    @Override
    public Void visitVariable(VariableElement variableElement, Void unused) {
        checkLine(variableElement);
        List<? extends AnnotationMirror> annotationMirrors = variableElement.getAnnotationMirrors();
        if (variableElement.getKind() == ElementKind.PARAMETER) {
            printAnnotations(annotationMirrors, false);
        } else {
            printAnnotations(annotationMirrors, true);
        }
        Set<Modifier> modifiers = variableElement.getModifiers();
        printModifiers(modifiers);
        builder.append(variableElement.asType()).append(" ");
        builder.append(variableElement.getSimpleName());
        if (variableElement.getKind() != ElementKind.PARAMETER) {
            builder.append(";");
        }
        return null;
    }

    @Override
    public Void visitExecutable(ExecutableElement executableElement, Void unused) {
        checkLine(executableElement);
        List<? extends AnnotationMirror> annotationMirrors = executableElement.getAnnotationMirrors();
        printAnnotations(annotationMirrors, true);
        Set<Modifier> modifiers = executableElement.getModifiers();
        printModifiers(modifiers);
        List<? extends TypeParameterElement> typeParameters = executableElement.getTypeParameters();
        if (typeParameters != null && !typeParameters.isEmpty()) {
            builder.append("<");
            for (int i = 0; i < typeParameters.size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                visitTypeParameter(typeParameters.get(i),  null);
            }
            builder.append("> ");
        }
        Name methName = executableElement.getSimpleName();
        if ("<init>".contentEquals(methName)) {
            methName = executableElement.getEnclosingElement().getSimpleName();
        } else {
            builder.append(executableElement.getReturnType()).append(" ");
        }
        builder.append(methName).append("(");
        List<? extends VariableElement> parameters = executableElement.getParameters();
        for (int i = 0; i < parameters.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            VariableElement parameter = parameters.get(i);
            visitVariable(parameter, null);
        }
        builder.append(")");
        List<? extends TypeMirror> thrownTypes = executableElement.getThrownTypes();
        if (thrownTypes != null && thrownTypes.size() > 0) {
            builder.append(" throws ");
            for (int i = 0; i < thrownTypes.size(); i++) {
                TypeMirror thrownType = thrownTypes.get(i);
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(thrownType);
            }
        }
        builder.append(";");
        return null;
    }

    @Override
    public Void visitTypeParameter(TypeParameterElement typeParameterElement, Void unused) {
        checkLine(typeParameterElement);
        builder.append(typeParameterElement.asType());
        return null;
    }

    @Override
    public Void visitUnknown(Element element, Void unused) {
        return null;
    }

    private void printAnnotations(List<? extends AnnotationMirror> mirrors, boolean newLine) {
        if (mirrors == null || mirrors.isEmpty()) {
            return;
        }
        for (AnnotationMirror mirror : mirrors) {
            builder.append("@").append(mirror.getAnnotationType());
            Map<? extends ExecutableElement, ? extends AnnotationValue> elementValues = mirror.getElementValues();
            if (elementValues == null || elementValues.isEmpty()) {
                if (newLine) {
                    println();
                    printTab();
                } else {
                    builder.append(" ");
                }
                return;
            }
            builder.append("(");
            Set<? extends Map.Entry<? extends ExecutableElement, ? extends AnnotationValue>> entries = elementValues.entrySet();
            if (elementValues.size() == 1) {
                builder.append(entries.iterator().next().getValue());
            } else {
                int i = 0;
                for (Map.Entry<? extends ExecutableElement, ? extends AnnotationValue> entry : entries) {
                    ExecutableElement method = entry.getKey();
                    AnnotationValue value = entry.getValue();
                    if (i > 0) {
                        builder.append(", ");
                    }
                    builder.append(method.getSimpleName()).append(" = ").append(value);
                    i++;
                }
            }
            builder.append(")");
            if (newLine) {
                println();
                printTab();
            } else {
                builder.append(" ");
            }
        }
    }

    private void printModifiers(Set<Modifier> modifiers) {
        if (modifiers.contains(Modifier.PUBLIC)) {
            builder.append("public ");
        }
        if (modifiers.contains(Modifier.PROTECTED)) {
            builder.append("protected ");
        }
        if (modifiers.contains(Modifier.PRIVATE)) {
            builder.append("private ");
        }
        if (modifiers.contains(Modifier.ABSTRACT)) {
            builder.append("abstract ");
        }
        if (modifiers.contains(Modifier.DEFAULT)) {
            builder.append("default ");
        }
        if (modifiers.contains(Modifier.STATIC)) {
            builder.append("static ");
        }
        if (modifiers.contains(Modifier.FINAL)) {
            builder.append("final ");
        }
        if (modifiers.contains(Modifier.TRANSIENT)) {
            builder.append("transient ");
        }
        if (modifiers.contains(Modifier.VOLATILE)) {
            builder.append("volatile ");
        }
        if (modifiers.contains(Modifier.SYNCHRONIZED)) {
            builder.append("synchronized ");
        }
        if (modifiers.contains(Modifier.NATIVE)) {
            builder.append("native ");
        }
        if (modifiers.contains(Modifier.STRICTFP)) {
            builder.append("strictfp ");
        }
    }

    private void checkLine(Element element) {
        if (element == target) {
            targetLine = currLine;
        }
    }

    private void println() {
        builder.append("\n");
        currLine++;
    }

    private void printTab() {
        for (int i = 0; i < tab; i++) {
            builder.append("\t");
        }
    }
}
