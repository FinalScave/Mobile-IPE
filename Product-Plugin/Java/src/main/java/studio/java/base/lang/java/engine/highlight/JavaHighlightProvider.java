package studio.java.base.lang.java.engine.highlight;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.highlight.HighlightProvider;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

import org.openjdk.source.tree.CompilationUnitTree;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaHighlightProvider extends JavaProvider implements HighlightProvider {

    public JavaHighlightProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<DocumentHighlight> documentHighlights(VirtualFile virtualFile, CancellationToken token) {
        File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();

        try (CompileTask task = context.compiler().compile(file)) {
            return color(task, task.root()).highlights;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public HighlightParams[] colors(CompileTask task) {
        Colorizer colorizer = new Colorizer(task.task);
        HighlightParams[] result = new HighlightParams[task.roots.size()];
        for (int i = 0; i < task.roots.size(); i++) {
            CompilationUnitTree root = task.roots.get(i);
            List<DocumentHighlight> highlights = new ArrayList<>();
            colorizer.scan(root, highlights);
            result[i] = new HighlightParams();
            result[i].uri = root.getSourceFile().toUri();
            result[i].highlights = highlights;
        }
        return result;
    }

    public HighlightParams color(CompileTask task, CompilationUnitTree root) {
        Colorizer colorizer = new Colorizer(task.task);
        List<DocumentHighlight> highlights = new ArrayList<>();
        colorizer.scan(root, highlights);
        HighlightParams params = new HighlightParams();
        params.uri = root.getSourceFile().toUri();
        params.highlights = highlights;
        return params;
    }
}
