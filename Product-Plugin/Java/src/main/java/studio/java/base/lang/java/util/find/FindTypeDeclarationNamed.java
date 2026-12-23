package studio.java.base.lang.java.util.find;

import com.rapid.util.text.StringJoiner;

import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.util.TreeScanner;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class FindTypeDeclarationNamed extends TreeScanner<ClassTree, String> {
    private List<CharSequence> qualifiedName = new ArrayList<>();

    @Override
    public ClassTree visitCompilationUnit(CompilationUnitTree t, String find) {
        String name = Objects.toString(t.getPackageName(), "");
        qualifiedName.add(name);
        return super.visitCompilationUnit(t, find);
    }

    @Override
    public ClassTree visitClass(ClassTree t, String find) {
        qualifiedName.add(t.getSimpleName());
        StringJoiner joiner = new StringJoiner(".");
        for (CharSequence charSequence : qualifiedName) {
            joiner.add(charSequence);
        }
        if (joiner.toString().equals(find)) {
            return t;
        }
        ClassTree recurse = super.visitClass(t, find);
        qualifiedName.remove(qualifiedName.size() - 1);
        return recurse;
    }

    @Override
    public ClassTree reduce(ClassTree a, ClassTree b) {
        if (a != null) return a;
        return b;
    }
}
