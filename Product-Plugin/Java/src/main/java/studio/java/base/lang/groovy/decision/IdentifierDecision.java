package studio.java.base.lang.groovy.decision;

import com.rapid.api.lang.engine.highlight.decision.DecisionResult;
import com.rapid.api.lang.engine.highlight.token.TokenModel;
import studio.java.base.lang.groovy.GroovyState;
import studio.java.base.lang.groovy.GroovyToken;

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public class IdentifierDecision extends AbstractDecision {

    @Override
    public Iterable<DecisionResult> decide(TokenModel model, GroovyState env) {
        if (model.token == GroovyToken.IDENTIFIER) {
            if (isPackage(model)) {
                return singleColor(EditorColorScheme.FIELD);
            }
            if (isMethod(model)) {
                return singleColor(EditorColorScheme.FUNCTION);
            }
            if (isType(model)) {
                return singleColor(EditorColorScheme.CLASS);
            }
            if (isVar(model)) {
                return singleColor(EditorColorScheme.FIELD);
            }
        }
        return refuse();
    }

    private boolean isPackage(TokenModel model) {
        TokenModel node = getPrevNonEmptyToken(model);
        while (node != null) {
            if (node.token == GroovyToken.DOT || node.token == GroovyToken.IDENTIFIER) {
                node = getPrevNonEmptyToken(node);
                if (node == null) {
                    break;
                }
            } else if (node.token == GroovyToken.PACKAGE) {
                return true;
            }
            node = node.prev;
        }
        return false;
    }

    private boolean isMethod(TokenModel model) {
        TokenModel next = getNextNonEmptyToken(model);
        if (next == null || model.next == null) {
            return false;
        }
        if (next.token == GroovyToken.LBRACE
                || next.token == GroovyToken.LPAREN
                || next.token == GroovyToken.IDENTIFIER
                || next.token == GroovyToken.STRING1
                || next.token == GroovyToken.STRING2
                || next.token == GroovyToken.STRING31
                || next.token == GroovyToken.STRING32
                || next.token == GroovyToken.INTEGER_LITERAL
                || next.token == GroovyToken.FLOATING_POINT_LITERAL
                || next.token == GroovyToken.TRUE
                || next.token == GroovyToken.FALSE) {
            return true;
        }
        return false;
    }

    private boolean isVar(TokenModel model) {
        TokenModel prev = getPrevNonEmptyToken(model);
        if (prev == null) {
            return false;
        }
        TokenModel next = getNextNonEmptyToken(model);
        if (next == null) {
            return false;
        }
        if ((prev.token == GroovyToken.DEF
                || prev.token == GroovyToken.IDENTIFIER
                || prev.token == GroovyToken.DOT)
                && next.token != GroovyToken.LPAREN) {
            return true;
        }
        return next.token == GroovyToken.COLON;
    }

    private boolean isType(TokenModel model) {
        TokenModel prev = getPrevNonEmptyToken(model);
        if (prev.token == GroovyToken.CLASS) {
            return true;
        }
        TokenModel next = getNextNonEmptyToken(model);
        if (next == null) {
            return false;
        }
        if (next.token == GroovyToken.DOT) {
            char ch = model.text.charAt(0);
            return Character.isUpperCase(ch);
        }
        next = next.next;
        if (next == null) {
            return false;
        }
        return next.token == GroovyToken.EQ;
    }
}
