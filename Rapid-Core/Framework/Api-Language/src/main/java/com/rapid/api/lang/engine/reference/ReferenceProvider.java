package com.rapid.api.lang.engine.reference;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.framework.data.document.Location;

import java.util.List;

public interface ReferenceProvider {
    List<Location> findReferences(DocumentPosition documentPosition, CancellationToken token);
}
