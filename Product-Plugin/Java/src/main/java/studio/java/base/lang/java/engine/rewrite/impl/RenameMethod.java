package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.RenameHelper;

import java.io.File;
import java.util.Collections;
import java.util.Map;
import java.util.logging.Logger;

import com.rapid.api.lang.engine.baseModel.TextEdit;

public class RenameMethod implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;
    final String newName;

    public RenameMethod(String className, String methodName, String[] erasedParameterTypes, String newName) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
        this.newName = newName;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        LOG.info("Rewrite " + className + "#" + methodName + " to " + newName + "...");
        File[] paths = compiler.findMemberReferences(className, methodName);
        if (paths.length == 0) {
            LOG.warning("...no references to " + className + "#" + methodName);
            return Collections.emptyMap();
        }
        LOG.info("...check " + paths.length + " files for references");
        try (CompileTask compile = compiler.compile(paths)) {
            RenameHelper helper = new RenameHelper(compile);
            Map<File, TextEdit[]> edits = helper.renameMethod(compile.roots, className, methodName, erasedParameterTypes, newName);
            return edits;
        }
    }

    private static final Logger LOG = Logger.getLogger("main");
}
