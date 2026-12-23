package studio.java.base.lang.java.color;

import static com.rapid.api.component.widget.editor.HighlightTokenGenerator.generate;

import com.rapid.api.component.widget.editor.HighlightToken;

public interface JavaHighlightToken extends HighlightToken {
    int INTERFACE = generate();
    int ENUM = generate();
    int ANNOTATION = generate();

    String KEY_INTERFACE = "INTERFACE";
    String KEY_ENUM = "ENUM";
    String KEY_ANNOTATION = "ANNOTATION";
}
