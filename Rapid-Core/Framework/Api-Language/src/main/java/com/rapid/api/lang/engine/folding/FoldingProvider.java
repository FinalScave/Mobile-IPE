package com.rapid.api.lang.engine.folding;

import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public interface FoldingProvider {
    List<FoldingRange> foldingRange(VirtualFile virtualFile);
}
