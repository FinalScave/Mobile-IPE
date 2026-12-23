package com.rapid.api.lang.engine.lint;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public interface LintProvider {
    List<Diagnostic> lint(VirtualFile virtualFile, CancellationToken token);
}
