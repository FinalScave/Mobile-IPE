package com.rapid.api.lang.engine.definition;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.framework.data.document.Location;

import java.util.List;

public interface DefinitionProvider {
    List<Location> gotoDefinitions(DocumentPosition documentPosition, CancellationToken token);
}
