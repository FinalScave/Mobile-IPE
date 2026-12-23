package com.rapid.api.lang.engine.source;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;

import java.util.List;

public interface SourceGeneratingProvider {
    List<CodeAction> codeActions(DocumentRange documentRange, CancellationToken token);
}
