package com.rapid.api.lang.engine.formatting;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;

import java.util.List;

public interface FormattingProvider {
    boolean shouldFormat(String changedText);

    List<TextEdit> formatting(DocumentRange documentRange, CancellationToken token);
}
