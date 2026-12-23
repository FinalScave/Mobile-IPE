package com.rapid.api.lang.engine.refactor;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;

import java.util.List;

public interface RefactorProvider {
    List<CodeAction> codeActions(DocumentRange documentRange, CancellationToken token);
}
