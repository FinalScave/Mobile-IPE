package cn.tiecode.foundation.project.file;

import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.api.project.structure.BasePSNavigation;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.PSNavClass;
import com.rapid.api.project.structure.PSNavEvent;
import com.rapid.api.project.structure.PSNavFunction;
import com.rapid.api.project.structure.PSNavGetter;
import com.rapid.api.project.structure.PSNavSetter;
import com.rapid.api.project.structure.PSObject;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

import java.util.ArrayList;
import java.util.List;

import cn.tiecode.compiler.ide.TCElementInfo;

/**
 * 编译单元展开动作
 *
 * @author Scave
 */
public class UnitExpansionCase implements PSObjectExpansionCase {

    @Override
    public boolean sortChildren() {
        return false;
    }

    @Override
    public boolean useCache() {
        return false;
    }

    @Override
    public List<? extends PSObject> getChildren(PSObject psObject, List<PSObjectFilter> filters) {
        if (!(psObject instanceof PSFile)) {
            return null;
        }
        PSFile psFile = (PSFile) psObject;
        List<PSNavClass> classes = new ArrayList<>();
        /*ParseService service = ParseService.getInstance();
        TCTree.TCCompilationUnit unit = service.getUnit(psFile.getVirtualFile().asURI());
        if (unit == null) {
            return null;
        }
        if (unit.classDefs == null) {
            return null;
        }
        for (TCTree.TCClass classDef : unit.classDefs) {
            if (classDef == null) {
                continue;
            }
            PSNavClass psNavClass = new PSNavClass(
                    psFile.getVirtualFile(),
                    String.valueOf(classDef.name),
                    new Position(classDef.position.getStartLine(), classDef.position.getStartColumn())
            );
            addClassMembers(psNavClass, classDef, psFile.getVirtualFile());
            classes.add(psNavClass);
        }*/
        return classes;
    }

    private void addClassMembers(PSNavClass navClass, TCElementInfo clazz, VirtualFile pointerVirtualFile) {
        /*TreePrinter printer = new TreePrinter();
        for (TCTree.TCAnnotated member : clazz.members) {
            BasePSNavigation childNav = null;
            Position position = new Position(
                    member.position.getStartLine(),
                    member.position.getStartColumn()
            );
            if (member.getKind() == Tree.Kind.METHOD) {
                TCTree.TCMethodDeclare method = (TCTree.TCMethodDeclare) member;
                String name = PrintHelper.printTypeSignature(method);
                if (method.category == MethodTree.Category.EVENT_DECLARE) {
                    childNav = new PSNavEvent(pointerVirtualFile, name, position);
                } else if (method.category == MethodTree.Category.GETTER) {
                    childNav = new PSNavGetter(pointerVirtualFile, name, position);
                } else if (method.category == MethodTree.Category.SETTER) {
                    childNav = new PSNavSetter(pointerVirtualFile, name, position);
                } else {
                    childNav = new PSNavFunction(pointerVirtualFile, name, position);
                }
            } else if (member.getKind() == Tree.Kind.EVENT) {
                childNav = new PSNavEvent(
                        pointerVirtualFile,
                        printer.getString(((TCTree.TCEvent) member).target) + ":" + member.name,
                        position
                );
            }
            if (childNav != null) {
                navClass.addChildren(childNav);
            }
        }*/
    }
}
