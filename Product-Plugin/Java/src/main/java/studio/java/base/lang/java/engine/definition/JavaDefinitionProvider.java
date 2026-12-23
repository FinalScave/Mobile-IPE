package studio.java.base.lang.java.engine.definition;

import android.util.ArrayMap;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.definition.DefinitionProvider;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.tools.javac.api.JavacTaskImpl;
import org.openjdk.tools.javac.api.JavacTrees;
import org.openjdk.tools.javac.code.Symbol;
import org.openjdk.tools.javac.tree.JCTree;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.file.ClassFileObject;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.engine.hover.FindHoverElement;
import studio.java.base.project.file.JavaClassVirtualFile;

public class JavaDefinitionProvider extends JavaProvider implements DefinitionProvider {
    public static Map<VirtualFile, String> classTextMap = new ArrayMap<>();

    public JavaDefinitionProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<Location> gotoDefinitions(DocumentPosition documentPosition, CancellationToken token) {
        int line = documentPosition.position.line + 1;
        int column = documentPosition.position.character + 1;
        VirtualFile virtualFile = documentPosition.virtualFile;
        CompileTask task = null;
        if (virtualFile instanceof LocalVirtualFile) {
            task = context.compiler().compile(((LocalVirtualFile) virtualFile).getPhysicalFile());
        } else {
            ClassFileObject object = new ClassFileObject(virtualFile);
            task = context.compiler().compile(Collections.singletonList(object));
        }
        try {
            CompilationUnitTree root = task.root();
            long position = root.getLineMap().getPosition(line, column);
            Element element = new FindHoverElement(task.task).scan(root, position);
            TypeElement typeElement = findClass(element);
            if (typeElement == null) {
                return null;
            }
            Symbol.ClassSymbol sym = (Symbol.ClassSymbol) typeElement;
            Location location = new Location();
            if (sym.classfile != null) {
                if (sym.classfile.getName().endsWith(".java")) {
                    location.virtualFile = new LocalVirtualFile(sym.sourcefile.toUri());
                } else {
                    location.virtualFile = new JavaClassVirtualFile(sym.name + ".class");
                }
            } else if (sym.sourcefile != null) {
                location.virtualFile = new LocalVirtualFile(sym.sourcefile.toUri());
            }
            if (location.virtualFile instanceof LocalVirtualFile) {
                JavacTaskImpl taskImpl = (JavacTaskImpl) task.task;
                JavacTrees trees = JavacTrees.instance(taskImpl.getContext());
                CompilationUnitTree targetRoot = trees.getPath(element).getCompilationUnit();
                JCTree tree = trees.getTree(element);
                LineMap lineMap = targetRoot.getLineMap();
                int lineNumber = (int) lineMap.getLineNumber(tree.pos);
                int columnNumber = (int) lineMap.getColumnNumber(tree.pos);
                location.range = new Range(
                        new Position(lineNumber - 1, columnNumber - 1),
                        null
                );
            } else {
                int lineNumber = printClassText(location.virtualFile, typeElement, element);
                location.range = new Range(new Position(lineNumber, 0), null);
            }
            return Collections.singletonList(location);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (task != null) {
                task.close();
            }
        }
        return null;
    }

    private int printClassText(VirtualFile virtualFile, TypeElement typeElement, Element target) {
        ElementPrinter printer = new ElementPrinter();
        String text = printer.printClass(typeElement, target);
        classTextMap.put(virtualFile, text);
        return printer.getTargetLine();
    }

    private TypeElement findClass(Element element) {
        while (element != null) {
            if (element instanceof TypeElement) {
                return (TypeElement) element;
            }
            element = element.getEnclosingElement();
        }
        return null;
    }
}
