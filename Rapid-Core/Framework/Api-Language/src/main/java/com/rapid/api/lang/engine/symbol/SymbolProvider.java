package com.rapid.api.lang.engine.symbol;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.framework.annotation.Experimental;
import com.rapid.framework.annotation.Unstable;
import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public interface SymbolProvider {
    /**
     * 当前代码文档的符号信息
     */
    @Experimental
    @Unstable
    List<DocumentSymbol> documentSymbols(VirtualFile virtualFile, CancellationToken token);

    /**
     * 查找整个工程中符号
     */
    List<SymbolInfo> workspaceSymbols(String keyword, CancellationToken token);
}
