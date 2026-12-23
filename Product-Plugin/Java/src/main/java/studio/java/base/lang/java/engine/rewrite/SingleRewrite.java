package studio.java.base.lang.java.engine.rewrite;

import com.rapid.api.lang.engine.baseModel.TextEdit;
import studio.java.base.lang.java.compiler.CompilerService;

/**
 * 单个Rewrite
 */
public interface SingleRewrite {
    TextEdit rewrite(CompilerService compiler);
}
