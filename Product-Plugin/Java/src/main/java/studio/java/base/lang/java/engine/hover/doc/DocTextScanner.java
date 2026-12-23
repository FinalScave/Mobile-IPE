package studio.java.base.lang.java.engine.hover.doc;

import org.openjdk.source.doctree.TextTree;
import org.openjdk.source.util.DocTreeScanner;

public class DocTextScanner extends DocTreeScanner<Void, StringBuilder> {
    @Override
    public Void visitText(TextTree tree, StringBuilder builder) {
        builder.append(tree.getBody());
        return super.visitText(tree, builder);
    }
}
