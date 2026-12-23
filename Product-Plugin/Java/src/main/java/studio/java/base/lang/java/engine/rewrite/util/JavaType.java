package studio.java.base.lang.java.engine.rewrite.util;

/** JavaType represents a potentially parameterized named type. */
public class JavaType {
    final String name;
    final JavaType[] parameters;

    public JavaType(String name, JavaType[] parameters) {
        this.name = name;
        this.parameters = parameters;
    }
}
