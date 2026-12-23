package com.rapid.api.lang.engine.element;

import com.rapid.api.lang.engine.baseModel.DocumentPosition;

public interface ElementProvider {
    Element element(DocumentPosition documentPosition);
}
