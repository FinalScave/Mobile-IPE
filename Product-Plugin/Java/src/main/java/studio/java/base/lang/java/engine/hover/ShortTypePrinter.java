package studio.java.base.lang.java.engine.hover;

import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.ArrayType;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ErrorType;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.type.IntersectionType;
import org.openjdk.javax.lang.model.type.NoType;
import org.openjdk.javax.lang.model.type.NullType;
import org.openjdk.javax.lang.model.type.PrimitiveType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.type.TypeVariable;
import org.openjdk.javax.lang.model.type.UnionType;
import org.openjdk.javax.lang.model.type.WildcardType;
import org.openjdk.javax.lang.model.util.AbstractTypeVisitor8;

import java.util.List;

// TODO this should be package-private once completions code is refactored
public class ShortTypePrinter extends AbstractTypeVisitor8<String, Void> {
    // TODO reduce usage of DEFAULT in favor of context-specific "suppress my own package" printer
    public static final ShortTypePrinter DEFAULT = new ShortTypePrinter("");
    public static final ShortTypePrinter NO_PACKAGE = new ShortTypePrinter("*");

    private final String packageContext;

    private ShortTypePrinter(String packageContext) {
        this.packageContext = packageContext;
    }

    public String print(TypeMirror type) {
        return type.accept(new ShortTypePrinter(packageContext), null);
    }

    @Override
    public String visitIntersection(IntersectionType t, Void aVoid) {
        List<? extends TypeMirror> bounds = t.getBounds();
        StringJoiner joiner = new StringJoiner(" & ");
        for (TypeMirror bound : bounds) {
            joiner.add(print(bound));
        }
        return joiner.toString();
    }

    @Override
    public String visitUnion(UnionType t, Void aVoid) {
        List<? extends TypeMirror> bounds = t.getAlternatives();
        StringJoiner joiner = new StringJoiner(" | ");
        for (TypeMirror bound : bounds) {
            joiner.add(print(bound));
        }
        return joiner.toString();
    }

    @Override
    public String visitPrimitive(PrimitiveType t, Void aVoid) {
        return t.toString();
    }

    @Override
    public String visitNull(NullType t, Void aVoid) {
        return t.toString();
    }

    @Override
    public String visitArray(ArrayType t, Void aVoid) {
        return print(t.getComponentType()) + "[]";
    }

    @Override
    public String visitDeclared(DeclaredType t, Void aVoid) {
        String result = t.asElement().toString();

        if (!t.getTypeArguments().isEmpty()) {
            List<? extends TypeMirror> bounds = t.getTypeArguments();
            StringJoiner joiner = new StringJoiner(", ");
            for (TypeMirror bound : bounds) {
                joiner.add(print(bound));
            }
            result += "<" + joiner.toString() + ">";
        }

        if (packageContext.equals("*")) return result.substring(result.lastIndexOf('.') + 1);
        else if (result.startsWith("java.lang")) return result.substring("java.lang.".length());
        else if (result.startsWith("java.util")) return result.substring("java.util.".length());
        else if (result.startsWith(packageContext))
            return result.substring(packageContext.length());
        else return result;
    }

    @Override
    public String visitError(ErrorType t, Void aVoid) {
        return "_";
    }

    @Override
    public String visitTypeVariable(TypeVariable t, Void aVoid) {
        String result = t.asElement().toString();
        // TypeMirror upper = t.getUpperBound();
        // NOTE this can create infinite recursion
        // if (!upper.toString().equals("java.lang.Object"))
        //     result += " extends " + print(upper);

        return result;
    }

    @Override
    public String visitWildcard(WildcardType t, Void aVoid) {
        String result = "?";

        if (t.getSuperBound() != null) result += " super " + print(t.getSuperBound());

        if (t.getExtendsBound() != null) result += " extends " + print(t.getExtendsBound());

        return result;
    }

    @Override
    public String visitExecutable(ExecutableType t, Void aVoid) {
        return t.toString();
    }

    @Override
    public String visitNoType(NoType t, Void aVoid) {
        return t.toString();
    }

    public static boolean missingParamNames(ExecutableElement e) {
        List<? extends VariableElement> bounds = e.getParameters();
        for (VariableElement bound : bounds) {
            if (!bound.getSimpleName().toString().matches("arg\\d+")) {
                return false;
            }
        }
        return true;
    }

    private String printArguments(ExecutableElement e) {
        StringJoiner result = new StringJoiner(", ");
        boolean missingParamNames = missingParamNames(e);
        for (VariableElement p : e.getParameters()) {
            StringBuilder s = new StringBuilder();
            s.append(print(p.asType()));
            if (!missingParamNames) {
                s.append(" ").append(p.getSimpleName());
            }
            result.add(s);
        }
        return result.toString();
    }

    String printMethod(ExecutableElement m) {
        if (m.getSimpleName().contentEquals("<init>")) {
            return m.getEnclosingElement().getSimpleName() + "(" + printArguments(m) + ")";
        } else {
            StringBuilder result = new StringBuilder();
            // static void foo
            if (m.getModifiers().contains(Modifier.STATIC)) result.append("static ");
            result.append(print(m.getReturnType())).append(" ");
            result.append(m.getSimpleName());
            // (int arg, String other)
            result.append("(").append(printArguments(m)).append(")");
            // throws Foo, Bar
            if (!m.getThrownTypes().isEmpty()) {
                result.append(" throws ");
                StringJoiner types = new StringJoiner(", ");
                for (TypeMirror t : m.getThrownTypes()) {
                    types.add(print(t));
                }
                result.append(types);
            }
            return result.toString();
        }
    }
}
