package com.rapid.api.component.widget.editor;

import static com.rapid.api.component.widget.editor.HighlightTokenGenerator.generate;

public interface HighlightToken {
    int IDENTIFIER = generate();
    int KEYWORD = generate();
    int COMMENT = generate();
    int LITERAL = generate();
    int STRING = generate();
    int OPERATOR = generate();
    int VARIABLE = generate();
    int FUNCTION = generate();
    int CLASS = generate();
}
