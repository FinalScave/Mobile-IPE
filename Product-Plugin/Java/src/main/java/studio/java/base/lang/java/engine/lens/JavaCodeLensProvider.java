package studio.java.base.lang.java.engine.lens;

import com.rapid.api.lang.engine.lens.CodeLens;
import com.rapid.api.lang.engine.lens.CodeLensProvider;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaCodeLensProvider extends JavaProvider implements CodeLensProvider {
    public JavaCodeLensProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<CodeLens> codeLens(VirtualFile virtualFile) {
        File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();
        ParseTask task = context.compiler().parse(file);
        List<CodeLens> list = new ArrayList<>();
        new FindCodeLenses(task.task).scan(task.root, list);
        return list;
    }
}
