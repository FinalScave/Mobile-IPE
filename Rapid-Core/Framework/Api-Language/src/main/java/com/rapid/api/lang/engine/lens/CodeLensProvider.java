package com.rapid.api.lang.engine.lens;

import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public interface CodeLensProvider {
    List<CodeLens> codeLens(VirtualFile virtualFile);
}
