package com.rapid.android.ui.widget.editor.highlight;

import static com.rapid.api.lang.engine.highlight.token.IdentifierToken.EOF;

import com.rapid.android.ui.widget.editor.model.QiCodeBlock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import io.github.rosemoe.sora.lang.analysis.SimpleAnalyzeManager;
import io.github.rosemoe.sora.lang.styling.CodeBlock;
import io.github.rosemoe.sora.lang.styling.MappedSpans;
import io.github.rosemoe.sora.lang.styling.Span;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.lang.styling.line.LineSideIcon;
import com.rapid.api.lang.engine.highlight.decision.Decision;
import com.rapid.api.lang.engine.highlight.decision.DecisionResult;
import com.rapid.api.lang.engine.highlight.token.IdentifierTokenizer;
import com.rapid.api.lang.engine.highlight.token.TokenModel;

public abstract class DecisionBaseAnalyzer<E> extends SimpleAnalyzeManager<E> {
    private final List<Decision<E>> decisions = new ArrayList<>();

    public void addDecision(Decision<E> decision) {
        decisions.add(decision);
    }

    public abstract TokenModel getTokenModel(CharSequence content);

    public abstract E getDecisionEnv();

    @Override
    public Styles analyze(StringBuilder text, SimpleAnalyzeManager<E>.Delegate<E> delegate) {
        MappedSpans.Builder builder = new MappedSpans.Builder();
        MappedSpans spans = builder.build();
        Styles styles = new Styles(spans, true);
        E decisionEnv = getDecisionEnv();
        List<CodeBlock> blocks = new ArrayList<>();
        TokenModel model = getTokenModel(text);
        for (;model != null;model = model.next) {
            boolean accept = false;
            for (Decision<E> decision : decisions) {
                Iterable<DecisionResult> results = decision.decide(model, decisionEnv);
                if (results == null) {
                    continue;
                }
                for (DecisionResult result : results) {
                    switch (result.kind) {
                        case ACCEPT:
                            DecisionResult.StyleContent styleContent = result.getContent();
                            builder.add(model.line, Span.obtain(model.column, makeStyle(styleContent)));
                            accept = true;
                            break;
                        case REFUSE:
                            continue;
                        case BLOCK_HEAD:
                            blocks.add(new QiCodeBlock(model.line, model.column, model.line, model.column));
                            break;
                        case BLOCK_TAIL:
                            if (!blocks.isEmpty()) {
                                DecisionResult.BlockContent blockContent = result.getContent();
                                CodeBlock block = blocks.remove(blocks.size() - 1);
                                if (blockContent == null || !blockContent.overLine) {
                                    block.endLine = model.line;
                                } else {
                                    block.endLine = model.line + 1;
                                }
                                if (blockContent != null && !blockContent.keepHeadAlign) {
                                    block.endColumn = model.column;
                                }
                                styles.addCodeBlock(block);
                            }
                            break;
                        case ICON:
                            DecisionResult.IconContent iconContent = result.getContent();
                            styles.addLineStyle(new LineSideIcon(model.line, iconContent.drawable));
                            break;
                    }
                }
            }
            if (!accept) {
                builder.add(model.line, Span.obtain(model.column, StyleMaker.forText()));
            }
        }
        if (model != null) {
            builder.determine(model.line);
        }
        return styles;
    }

    protected TokenModel getIdentifierTokenModel(CharSequence content) {
        TokenModel head = null;
        TokenModel node = null;
        IdentifierTokenizer tokenizer = new IdentifierTokenizer(content);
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

    private long makeStyle(DecisionResult.StyleContent content) {
        return TextStyle.makeStyle(
                content.foregroundId,
                content.backgroundId,
                content.bold,
                content.italic,
                false);
    }
}
