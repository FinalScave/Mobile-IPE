package studio.java.base.lang.java.element;

import com.rapid.api.lang.engine.element.ElementVisitor;
import com.rapid.api.lang.engine.element.TypeElement;
import com.rapid.api.lang.engine.element.VariableElement;

public class JavaVariable extends JavaNamedElement implements VariableElement {

    public Object constValue;
    public TypeElement type;

    @Override
    public <R, P> R accept(ElementVisitor<R, P> visitor, P p) {
        return visitor.visitVariableElement(this, p);
    }

    @Override
    public TypeElement getType() {
        return type;
    }

    @Override
    public Object getConstValue() {
        return constValue;
    }
}
