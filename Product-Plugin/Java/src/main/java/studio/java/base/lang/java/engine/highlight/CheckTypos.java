package studio.java.base.lang.java.engine.highlight;

import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.spelling.SpellingChecker;

import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;

import java.util.Map;

class CheckTypos extends TreePathScanner<Void, Map<TreePath, String>> {

    SpellingChecker spellingChecker;

    public CheckTypos() {
        this.spellingChecker = Platform.getService(ProjectServiceKeys.SPELLING_CHECKER);
    }

    @Override
    public Void visitClass(ClassTree t, Map<TreePath, String> typos) {
        String text = t.getSimpleName().toString();
        if (!spellingChecker.isCorrect(text)) {
            typos.put(getCurrentPath(), text);
        }
        return super.visitClass(t, typos);
    }

    @Override
    public Void visitIdentifier(IdentifierTree t, Map<TreePath, String> typos) {
        String text = t.getName().toString();
        if (!spellingChecker.isCorrect(text)) {
            typos.put(getCurrentPath(), text);
        }
        return super.visitIdentifier(t, typos);
    }

    @Override
    public Void visitMemberSelect(MemberSelectTree t, Map<TreePath, String> typos) {
        String text = t.getIdentifier().toString();
        if ("*".equals(text)) {
            return super.visitMemberSelect(t, typos);
        }
        if (!spellingChecker.isCorrect(text)) {
            typos.put(getCurrentPath(), text);
        }
        return super.visitMemberSelect(t, typos);
    }

    @Override
    public Void visitVariable(VariableTree t, Map<TreePath, String> typos) {
        String text = t.getName().toString();
        if (!spellingChecker.isCorrect(text)) {
            typos.put(getCurrentPath(), text);
        }
        return super.visitVariable(t, typos);
    }
}
