package studio.java.base.lang.groovy.decision;

import static studio.java.base.lang.groovy.GroovyToken.*;

import com.rapid.api.lang.engine.highlight.decision.DecisionResult;
import com.rapid.api.lang.engine.highlight.token.TokenModel;
import studio.java.base.lang.groovy.GroovyState;

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public class BasicDecision extends AbstractDecision {
    @Override
    public Iterable<DecisionResult> decide(TokenModel model, GroovyState env) {
        switch (model.token) {
            case PACKAGE:
            case IMPORT:
            case CLASS:
            case ENUM:
            case TRAIT:
            case EXTENDS:
            case IMPLEMENTS:
            case FOR:
            case IN:
            case DO:
            case WHILE:
            case CONTINUE:
            case BREAK:
            case GOTO:
            case IF:
            case ELSE:
            case SWITCH:
            case CASE:
            case DEFAULT:
            case RETURN:
            case TRY:
            case CATCH:
            case FINALLY:
            case AS:
            case ASSERT:
            case NEW:
            case INSTANCEOF:
            case CONST:
            case DEF:
            case THROW:
            case THROWS:
            case TRUE:
            case FALSE:
            case NULL:
            case SUPER:
            case THIS: {
                DecisionResult result = new DecisionResult(
                        DecisionResult.ResultKind.ACCEPT,
                        new DecisionResult.StyleContent(
                                EditorColorScheme.KEYWORD, true, false)
                );
                return single(result);
            }
            case LBRACE: {
                DecisionResult blockResult = new DecisionResult(
                        DecisionResult.ResultKind.BLOCK_HEAD,
                        new DecisionResult.BlockContent()
                );
                DecisionResult colorResult = new DecisionResult(
                        DecisionResult.ResultKind.ACCEPT,
                        new DecisionResult.StyleContent(EditorColorScheme.OPERATOR)
                );
                return results(colorResult, blockResult);
            }
            case RBRACE: {
                DecisionResult blockResult = new DecisionResult(
                        DecisionResult.ResultKind.BLOCK_TAIL,
                        new DecisionResult.BlockContent()
                );
                DecisionResult colorResult = new DecisionResult(
                        DecisionResult.ResultKind.ACCEPT,
                        new DecisionResult.StyleContent(EditorColorScheme.OPERATOR)
                );
                return results(colorResult, blockResult);
            }
            case LPAREN:
            case RPAREN:
            case LBRACK:
            case RBRACK:
            case SEMICOLON:
            case COMMA:
            case DOT:
            case ELLIPSIS:
            case AT:
            case EQ:
            case GT:
            case LT:
            case NOT:
            case COMP:
            case QUESTION:
            case COLON:
            case EQEQ:
            case LTEQ:
            case GTEQ:
            case NOTEQ:
            case ANDAND:
            case OROR:
            case PLUSPLUS:
            case MINUSMINUS:
            case PLUS:
            case MINUS:
            case MULT:
            case DIV:
            case AND:
            case OR:
            case XOR:
            case MOD:
            case LSHIFT:
            case RSHIFT:
            case PLUSEQ:
            case MINUSEQ:
            case MULTEQ:
            case DIVEQ:
            case ANDEQ:
            case OREQ:
            case XOREQ:
            case MODEQ:
            case LSHIFTEQ:
            case RSHIFTEQ:
                return singleColor(EditorColorScheme.OPERATOR);
            case INTEGER_LITERAL:
            case FLOATING_POINT_LITERAL:
                return singleColor(EditorColorScheme.LITERAL);
            case SINGLE_LINE_COMMENT:
            case LONG_COMMENT:
                return singleColor(EditorColorScheme.COMMENT);
            case STRING1:
            case STRING2:
            case STRING31:
            case STRING32:
                return singleColor(EditorColorScheme.STRING);
        }
        return refuse();
    }
}