package cn.tiecode.foundation.lang.tie.color;

import static com.rapid.api.component.widget.editor.HighlightTokenGenerator.generate;

import com.rapid.api.component.widget.editor.HighlightToken;

public interface TieHighlightToken extends HighlightToken {
    int ANNOTATION = generate();

    String KEY_ANNOTATION = "ANNOTATION";
}
