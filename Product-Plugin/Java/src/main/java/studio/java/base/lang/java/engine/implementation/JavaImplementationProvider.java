package studio.java.base.lang.java.engine.implementation;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.implementation.ImplementationProvider;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;
import org.openjdk.tools.javac.tree.JCTree;

import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.file.JavaFileStore;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.util.RangeHelper;
import studio.java.base.lang.java.util.find.FindNameAt;

public class JavaImplementationProvider extends JavaProvider implements ImplementationProvider {
    private CompilerService compiler;

    public JavaImplementationProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<Location> gotoImplementation(DocumentPosition documentPosition, CancellationToken token) {
        this.compiler = context.compiler();

        File file = ((LocalVirtualFile) documentPosition.virtualFile).getPhysicalFile();
        int line = documentPosition.position.line + 1;
        int column = documentPosition.position.character + 1;

        try (CompileTask task = compiler.compile(file)) {
            CompilationUnitTree root = task.root();
            long cursor = root.getLineMap().getPosition(line, column);
            TreePath path = new FindNameAt(task).scan(root, cursor);
            if (path == null) {
                return null;
            }
            Element el = Trees.instance(task.task).getElement(path);
            if (el == null) {
                return null;
            }
            if (isInterface(el)) {
                return findInterfaceImplementations((TypeElement) el);
            } else if (isInterfaceMethod(el)) {
                return findMethodImplementations((ExecutableElement) el);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<Location> findInterfaceImplementations(TypeElement element) {
        try (CompileTask task = compiler.compileAll(JavaFileStore.all())) {
            List<Location> locations = new ArrayList<>();
            Trees trees = Trees.instance(task.task);
            SourcePositions sourcePositions = trees.getSourcePositions();
            for (CompilationUnitTree root : task.roots) {
                List<ClassTree> classTrees = new ArrayList<>();
                new FindInterfaceImplementation(element, trees).scan(root, classTrees);
                if (classTrees.isEmpty()) {
                    continue;
                }
                URI uri = root.getSourceFile().toUri();
                for (ClassTree classTree : classTrees) {
                    JCTree.JCClassDecl tree = (JCTree.JCClassDecl) classTree;
                    long start = sourcePositions.getStartPosition(root, tree);
                    long end = sourcePositions.getEndPosition(root, tree);
                    Range range = RangeHelper.range(root, start, end);
                    Location location = new Location(new LocalVirtualFile(uri), range);
                    locations.add(location);
                }
            }
            return locations;
        }
    }

    private List<Location> findMethodImplementations(ExecutableElement element) {
        try (CompileTask task = compiler.compileAll(JavaFileStore.all())) {
            List<Location> locations = new ArrayList<>();
            Trees trees = Trees.instance(task.task);
            SourcePositions sourcePositions = trees.getSourcePositions();
            TypeElement type = (TypeElement) element.getEnclosingElement();
            for (CompilationUnitTree root : task.roots) {
                List<MethodTree> methodTrees = new ArrayList<>();
                new FindMethodImplementation(type, element, trees).scan(root, methodTrees);
                if (methodTrees.isEmpty()) {
                    continue;
                }
                URI uri = root.getSourceFile().toUri();
                for (MethodTree methodTree : methodTrees) {
                    JCTree.JCMethodDecl tree = (JCTree.JCMethodDecl) methodTree;
                    long start = sourcePositions.getStartPosition(root, tree);
                    long end = sourcePositions.getEndPosition(root, tree);
                    Range range = RangeHelper.range(root, start, end);
                    Location location = new Location(new LocalVirtualFile(uri), range);
                    locations.add(location);
                }
            }
            return locations;
        }
    }

    private boolean isInterface(Element element) {
        if (element instanceof TypeElement) {
            TypeElement typeElement = (TypeElement) element;
            if (typeElement.getKind() == ElementKind.INTERFACE) {
                return true;
            }
        }
        return false;
    }

    private boolean isInterfaceMethod(Element element) {
        if (element.getKind() != ElementKind.METHOD) {
            return false;
        }
        Element enclosingElement = element.getEnclosingElement();
        if (enclosingElement instanceof TypeElement) {
            TypeElement typeElement = (TypeElement) enclosingElement;
            if (typeElement.getKind() == ElementKind.INTERFACE) {
                return true;
            }
        }
        return false;
    }
}
