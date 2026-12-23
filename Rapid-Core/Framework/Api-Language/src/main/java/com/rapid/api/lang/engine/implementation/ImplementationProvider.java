package com.rapid.api.lang.engine.implementation;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.framework.data.document.Location;

import java.util.List;

public interface ImplementationProvider {
    List<Location> gotoImplementation(DocumentPosition documentPosition, CancellationToken token);
}
