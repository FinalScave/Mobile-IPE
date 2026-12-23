package studio.java.base.lang.java.element;

import com.rapid.api.lang.engine.element.ElementVisitor;
import com.rapid.api.lang.engine.element.ValuedElement;

public class JavaValue extends JavaElement implements ValuedElement {
    public Object value;
    public int valueKind;

    @Override
    public <R, P> R accept(ElementVisitor<R, P> visitor, P p) {
        return visitor.visitValuedElement(this, p);
    }

    @Override
    public Object getValue() {
        return value;
    }

    @Override
    public int getValueKind() {
        return valueKind;
    }
}
