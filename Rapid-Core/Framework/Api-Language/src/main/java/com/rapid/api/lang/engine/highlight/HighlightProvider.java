package com.rapid.api.lang.engine.highlight;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public interface HighlightProvider {
    List<DocumentHighlight> documentHighlights(VirtualFile virtualFile, CancellationToken token);
}
