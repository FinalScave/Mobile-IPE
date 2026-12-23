package com.rapid.api.lang.engine.hover;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;

public interface HoverProvider {
    Hover hover(DocumentPosition documentPosition, CancellationToken token);
}
