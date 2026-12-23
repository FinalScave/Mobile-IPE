package studio.java.base.lang.java.engine.rewrite;

import studio.java.base.lang.java.compiler.CompilerService;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

public interface WorkspaceRewrite {
    /** Perform a rewrite across the entire codebase. */
    Map<File, TextEdit[]> rewrite(CompilerService compiler);
    /** CANCELLED signals that the rewrite couldn't be completed. */
    Map<File, TextEdit[]> CANCELLED = Collections.emptyMap();
}
