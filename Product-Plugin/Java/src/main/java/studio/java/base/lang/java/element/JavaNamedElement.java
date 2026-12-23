package studio.java.base.lang.java.element;

import com.rapid.api.lang.engine.element.NamedElement;

public abstract class JavaNamedElement extends JavaElement implements NamedElement {
    public String name;

    @Override
    public String getName() {
        return name;
    }
}
