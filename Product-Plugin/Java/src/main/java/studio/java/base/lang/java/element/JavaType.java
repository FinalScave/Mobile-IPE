package studio.java.base.lang.java.element;

import com.rapid.api.lang.engine.element.ElementVisitor;
import com.rapid.api.lang.engine.element.TypeElement;

public class JavaType extends JavaNamedElement implements TypeElement {

    public String qualifiedName;
    public int typeKind;

    @Override
    public <R, P> R accept(ElementVisitor<R, P> visitor, P p) {
        return visitor.visitTypeElement(this, p);
    }

    @Override
    public String getQualifiedName() {
        return qualifiedName;
    }

    @Override
    public int getTypeKind() {
        return typeKind;
    }
}
