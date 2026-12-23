package com.rapid.api.lang.engine.signature;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;

public interface SignatureProvider {
    boolean shouldTrigger(String insertedText);

    SignatureHelp signatureHelp(DocumentPosition documentPosition, CancellationToken token);
}
