package com.rapid.api.lang.engine.element;

/**
 * Element visitor
 * @author Scave
 */
public interface ElementVisitor<R, P> {

    R visitVariableElement(VariableElement element, P p);

    R visitExecutableElement(ExecutableElement element, P p);

    R visitTypeElement(TypeElement element, P p);

    R visitValuedElement(ValuedElement element, P p);
}
