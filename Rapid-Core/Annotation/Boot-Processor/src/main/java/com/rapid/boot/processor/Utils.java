package com.rapid.boot.processor;

import com.rapid.boot.annotation.JSModule;
import com.sun.tools.javac.util.Names;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.TypeElement;

final class Utils {
    static boolean isKotlinStub(TypeElement moduleClass, Names names) {
        java.util.List<? extends AnnotationMirror> annotationMirrors = moduleClass.getAnnotationMirrors();
        for (AnnotationMirror annotationMirror : annotationMirrors) {
            TypeElement element = (TypeElement) annotationMirror.getAnnotationType().asElement();
            if (element.getQualifiedName() == names.fromString("kotlin.Metadata")) {
                return true;
            }
        }
        return false;
    }

    static String getModuleName(TypeElement moduleClass) {
        JSModule jsModule = moduleClass.getAnnotation(JSModule.class);
        String name = jsModule.name();
        if ("".equals(name)) {
            name = moduleClass.getSimpleName().toString();
        }
        return name;
    }
}
