package studio.java.base.lang.java.element;

import java.util.ArrayList;
import java.util.List;

import com.rapid.api.lang.engine.element.ElementVisitor;
import com.rapid.api.lang.engine.element.ExecutableElement;
import com.rapid.api.lang.engine.element.TypeElement;
import com.rapid.api.lang.engine.element.VariableElement;

public class JavaMethod extends JavaNamedElement implements ExecutableElement {

    public List<JavaVariable> parameters;
    public TypeElement returnType;

    public void addParameter(JavaVariable param) {
        if (this.parameters == null) {
            this.parameters = new ArrayList<>();
        }
        parameters.add(param);
    }

    @Override
    public <R, P> R accept(ElementVisitor<R, P> visitor, P p) {
        return visitor.visitExecutableElement(this, p);
    }

    @Override
    public List<? extends VariableElement> getParameters() {
        return parameters;
    }

    @Override
    public TypeElement getReturnType() {
        return returnType;
    }
}
