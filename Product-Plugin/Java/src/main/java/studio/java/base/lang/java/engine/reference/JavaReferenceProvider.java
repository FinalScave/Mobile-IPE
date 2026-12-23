package studio.java.base.lang.java.engine.reference;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.reference.ReferenceProvider;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.util.TreePath;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.util.find.FindHelper;

public class JavaReferenceProvider extends JavaProvider implements ReferenceProvider {
    private CompilerService compiler;

    public JavaReferenceProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<Location> findReferences(DocumentPosition documentPosition, CancellationToken token) {
        this.compiler = context.compiler();

        File file = ((LocalVirtualFile) documentPosition.virtualFile).getPhysicalFile();
        int line = documentPosition.position.line + 1;
        int column = documentPosition.position.character + 1;

        try (CompileTask task = compiler.compile(file)) {
            Element element = NavigationHelper.findElement(task, file, line, column);
            if (element == null) return null;
            if (NavigationHelper.isLocal(element)) {
                return findReferences(task, file, line, column);
            }
            if (NavigationHelper.isType(element)) {
                TypeElement type = (TypeElement) element;
                String className = type.getQualifiedName().toString();
                return findTypeReferences(className, file, line, column);
            }
            if (NavigationHelper.isMember(element)) {
                TypeElement parentClass = (TypeElement) element.getEnclosingElement();
                String className = parentClass.getQualifiedName().toString();
                String memberName = element.getSimpleName().toString();
                if (memberName.equals("<init>")) {
                    memberName = parentClass.getSimpleName().toString();
                }
                return findMemberReferences(className, memberName, file, line, column);
            }
            return null;
        }
    }

    private List<Location> findTypeReferences(String className, File file, int line, int column) {
        File[] files = compiler.findTypeReferences(className);
        if (files.length == 0) return null;
        try (CompileTask task = compiler.compile(files)) {
            return findReferences(task, file, line, column);
        }
    }

    private List<Location> findMemberReferences(String className, String memberName, File file, int line, int column) {
        File[] files = compiler.findMemberReferences(className, memberName);
        if (files.length == 0) return null;
        try (CompileTask task = compiler.compile(files)) {
            return findReferences(task, file, line, column);
        }
    }

    private List<Location> findReferences(CompileTask task, File file, int line, int column) {
        Element element = NavigationHelper.findElement(task, file, line, column);
        ArrayList<TreePath> paths = new ArrayList<TreePath>();
        for (CompilationUnitTree root : task.roots) {
            new FindReferences(task.task, element).scan(root, paths);
        }
        ArrayList<Location> locations = new ArrayList<Location>();
        for (TreePath p : paths) {
            locations.add(FindHelper.location(task, p));
        }
        return locations;
    }
}
