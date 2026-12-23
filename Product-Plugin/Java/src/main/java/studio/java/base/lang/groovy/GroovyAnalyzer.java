package studio.java.base.lang.groovy;


import static studio.java.base.lang.groovy.GroovyToken.EOF;

import androidx.annotation.Nullable;

import com.rapid.api.lang.engine.highlight.token.TokenModel;
import com.rapid.android.ui.widget.editor.highlight.DecisionBaseAnalyzer;
import studio.java.base.lang.groovy.decision.BasicDecision;
import studio.java.base.lang.groovy.decision.IdentifierDecision;

import java.io.IOException;

import io.github.rosemoe.sora.lang.analysis.StyleReceiver;
import io.github.rosemoe.sora.lang.brackets.BracketsProvider;
import io.github.rosemoe.sora.lang.brackets.OnlineBracketsMatcher;

public class GroovyAnalyzer extends DecisionBaseAnalyzer<GroovyState> {
    private final static char[] brackets = {'(', ')', '[', ']', '{', '}'};
    private final static int bracketsLimit = 1000;
    private final BracketsProvider bracketsProvider;
    private StyleReceiver receiver;

    public GroovyAnalyzer() {
        this.bracketsProvider = new OnlineBracketsMatcher(brackets, bracketsLimit);
        addDecision(new BasicDecision());
        addDecision(new IdentifierDecision());
    }

    @Override
    public void setReceiver(@Nullable StyleReceiver receiver) {
        super.setReceiver(receiver);
        this.receiver = receiver;
    }

    @Override
    public TokenModel getTokenModel(CharSequence content) {
        receiver.updateBracketProvider(this, bracketsProvider);
        TokenModel head = null;
        TokenModel node = null;
        GroovyTokenizer tokenizer = new GroovyTokenizer(content);
        try {
            while (true) {
                int token = tokenizer.yylex();
                if (token == EOF) {
                    break;
                }
                int line = tokenizer.yyline();
                int column = tokenizer.yycolumn();
                int index = tokenizer.yychar();
                String text = tokenizer.yytext();
                if (node == null) {
                    node = new TokenModel(token, line, column, index, text);
                    head = node;
                } else {
                    TokenModel curr = node;
                    node =  new TokenModel(token, line, column, index, text);
                    curr.next = node;
                    node.prev = curr;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return head;
    }

    @Override
    public GroovyState getDecisionEnv() {
        return new GroovyState();
    }
}