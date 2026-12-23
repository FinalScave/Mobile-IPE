package studio.java.base.lang.java.engine.lint;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.lint.LintProvider;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

import java.io.File;
import java.util.Collections;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileContext;
import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.engine.highlight.ErrorEngine;
import studio.java.base.lang.java.engine.highlight.ErrorParams;

public class JavaLintProvider extends JavaProvider implements LintProvider {

    public JavaLintProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<Diagnostic> lint(VirtualFile virtualFile, CancellationToken token) {
        File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();
        CompileTask task = null;
        try {
            CompileContext.checkCanceled();
            task = context.compiler().compile(file);
            ErrorParams errorParams = new ErrorEngine(task).error(task.root());
            return errorParams.diagnostics;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (task != null) {
                task.close();
            }
        }
        return Collections.emptyList();
    }
}
