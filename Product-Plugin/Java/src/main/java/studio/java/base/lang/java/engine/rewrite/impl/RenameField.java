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

public class RenameField implements WorkspaceRewrite {
    final String className, fieldName, newName;

    public RenameField(String className, String fieldName, String newName) {
        this.className = className;
        this.fieldName = fieldName;
        this.newName = newName;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        LOG.info("Rewrite " + className + "#" + fieldName + " to " + newName + "...");
        File[] paths = compiler.findMemberReferences(className, fieldName);
        if (paths.length == 0) {
            LOG.warning("...no references to " + className + "#" + fieldName);
            return Collections.emptyMap();
        }
        LOG.info("...check " + paths.length + " files for references");
        try (CompileTask compile = compiler.compile(paths)) {
            RenameHelper helper = new RenameHelper(compile);
            Map<File, TextEdit[]> edits = helper.renameField(compile.roots, className, fieldName, newName);
            return edits;
        }
    }

    private static final Logger LOG = Logger.getLogger("main");
}
