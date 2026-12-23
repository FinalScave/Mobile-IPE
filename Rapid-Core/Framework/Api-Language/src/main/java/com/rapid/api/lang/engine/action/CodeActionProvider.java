package com.rapid.api.lang.engine.action;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentRange;

import java.util.List;

public interface CodeActionProvider {
    List<CodeAction> codeActions(DocumentRange documentRange, CodeActionContext context, CancellationToken token);
}
