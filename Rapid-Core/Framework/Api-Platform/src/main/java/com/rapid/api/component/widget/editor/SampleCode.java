package com.rapid.api.component.widget.editor;

import static com.rapid.api.lang.engine.highlight.token.IdentifierToken.AT;
import static com.rapid.api.lang.engine.highlight.token.IdentifierToken.IDENTIFIER;
import static com.rapid.api.lang.engine.highlight.token.IdentifierToken.NEWLINE;
import static com.rapid.api.lang.engine.highlight.token.IdentifierToken.SHARP;

import androidx.annotation.NonNull;

import com.rapid.api.lang.engine.highlight.token.IdentifierToken;
import com.rapid.api.lang.engine.highlight.token.IdentifierTokenizer;
import com.rapid.framework.data.document.Position;
import com.rapid.util.Pair;
import com.rapid.util.file.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SampleCode {
    private final String languageId;
    private final String text;
    private final List<HighlightPosition> highlightPositions;

    public SampleCode(String languageId, String text) {
        this.languageId = languageId;
        this.text = text;
        this.highlightPositions = new ArrayList<>();
    }

    public SampleCode(String languageId, String text, List<HighlightPosition> highlightPositions) {
        this.languageId = languageId;
        this.text = text;
        this.highlightPositions = highlightPositions;
    }

    public void addHighlightPosition(HighlightPosition position) {
        highlightPositions.add(position);
    }

    public String getLanguageId() {
        return languageId;
    }

    public String getText() {
        return text;
    }

    public List<HighlightPosition> getHighlightPositions() {
        return highlightPositions;
    }

    public static SampleCode fromCsml(String csml, EditorTheme editorTheme) {
        CsmlParser parser = new CsmlParser();
        CsmlModel model = parser.parse(csml);
        System.out.println(model);
        SampleCode code = new SampleCode(model.languageId, model.codeSource);
        ColorConfigGroup parentGroup = null;
        ColorConfigGroup group = editorTheme.findColorConfig(model.languageId);
        if (group != null) {
            parentGroup = editorTheme.findColorConfig(group.getParentId());
        }
        if (group != null) {
            for (Pair<String, Position> pair : model.highlights) {
                ColorConfig item = group.findConfigItem(pair.key);
                if (item == null) {
                    if (parentGroup != null) {
                        item = parentGroup.findConfigItem(pair.key);
                    }
                }
                if (item == null) {
                    continue;
                }
                HighlightPosition highlight = new HighlightPosition();
                highlight.highlightToken = item.highlightToken;
                highlight.position = pair.value;
                code.addHighlightPosition(highlight);
            }
        }
        return code;
    }

    public static SampleCode fromCsml(InputStream in, EditorTheme editorTheme) throws IOException {
        return fromCsml(StreamUtils.readStream(in), editorTheme);
    }

    public static class HighlightPosition {
        public int highlightToken;
        public Position position;

        public HighlightPosition() {
        }
    }

    private static class CsmlModel {
        String languageId;
        String codeSource;
        List<Pair<String, Position>> highlights;

        @NonNull
        @Override
        public String toString() {
            StringBuilder builder = new StringBuilder();
            builder.append("languageId: ").append(languageId).append("\n");
            builder.append("text: ").append(codeSource).append("\n");
            builder.append("[");
            for (Pair<String, Position> highlight : highlights) {
                builder.append("key: ").append(highlight.key).append(", pos: ").append(highlight.value).append("\n");
            }
            builder.append("]");
            return builder.toString();
        }
    }

    private static class CsmlParser {
        CsmlModel parse(CharSequence content) {
            CsmlModel model = new CsmlModel();
            List<Pair<String, Position>> highlights = new ArrayList<>();
            IdentifierTokenizer tokenizer = new IdentifierTokenizer(content);
            int line = 0;
            int column;
            int token;
            int prevToken = -1;
            String prevText = null;
            int state = 0;
            int extraLines = 0;
            int extraColumns = 0;
            StringBuilder builder = new StringBuilder();
            try {
                while ((token = tokenizer.yylex()) != IdentifierToken.EOF) {
                    int oldLine = line;
                    line = tokenizer.yyline();
                    if (oldLine != line) {
                        extraColumns = 0;
                    }
                    column = tokenizer.yycolumn();
                    String text = tokenizer.yytext();
                    switch (token) {
                        case NEWLINE:
                            if (state != 1 && state != 2) {
                                builder.append(text);
                            } else {
                                extraLines++;
                            }
                            break;
                        case AT:
                            if (state == 0) {
                                state = 1;
                            } else {
                                builder.append(text);
                            }
                            break;
                        case IDENTIFIER:
                            if (state == 1) {
                                model.languageId = text;
                                state = 2;
                            } else if (state == 3) {
                                extraColumns += text.length();
                                state = 4;
                            } else {
                                builder.append(text);
                            }
                            break;
                        case SHARP:
                            if (state == 2 || state == 5) {
                                state = 3;
                                extraColumns++;
                            } else if (state == 4) {
                                state = 5;
                                extraColumns++;
                                highlights.add(new Pair<>(prevText,
                                        new Position(line - extraLines, column + 1 - extraColumns)));
                            } else {
                                builder.append(text);
                            }
                            break;
                        default:
                            builder.append(text);
                            break;
                    }
                    prevToken = token;
                    prevText = text;
                }
            } catch (IOException e) {
                // ignore
            }
            model.highlights = highlights;
            model.codeSource = builder.toString();
            return model;
        }
    }
}
