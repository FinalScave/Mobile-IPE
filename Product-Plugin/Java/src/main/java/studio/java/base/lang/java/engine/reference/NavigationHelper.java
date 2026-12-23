package studio.java.base.lang.java.engine.reference;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.util.find.FindNameAt;

import java.io.File;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

public class NavigationHelper {

    static Element findElement(CompileTask task, File file, int line, int column) {
        for (CompilationUnitTree root : task.roots) {
            if (root.getSourceFile().toUri().equals(file.toURI())) {
                Trees trees = Trees.instance(task.task);
                long cursor = root.getLineMap().getPosition(line, column);
                TreePath path = new FindNameAt(task).scan(root, cursor);
                if (path == null) return null;
                return trees.getElement(path);
            }
        }
        throw new RuntimeException("file not found");
    }

    static boolean isLocal(Element element) {
        if (element.getModifiers().contains(Modifier.PRIVATE)) {
            return true;
        }
        switch (element.getKind()) {
            case EXCEPTION_PARAMETER:
            case LOCAL_VARIABLE:
            case PARAMETER:
            case TYPE_PARAMETER:
                return true;
            default:
                return false;
        }
    }

    static boolean isMember(Element element) {
        switch (element.getKind()) {
            case ENUM_CONSTANT:
            case FIELD:
            case METHOD:
            case CONSTRUCTOR:
                return true;
            default:
                return false;
        }
    }

    static boolean isType(Element element) {
        switch (element.getKind()) {
            case ANNOTATION_TYPE:
            case CLASS:
            case ENUM:
            case INTERFACE:
                return true;
            default:
                return false;
        }
    }
}
