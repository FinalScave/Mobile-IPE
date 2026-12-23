package studio.java.base.lang.java.engine.hover.doc;

import studio.java.base.lang.java.engine.hover.HtmlPrintHelper;

import org.openjdk.source.doctree.AuthorTree;
import org.openjdk.source.doctree.ParamTree;
import org.openjdk.source.doctree.ReturnTree;
import org.openjdk.source.util.DocTreeScanner;

public class SimpleDocScanner extends DocTreeScanner<Void, StringBuilder> {
    @Override
    public Void visitAuthor(AuthorTree tree, StringBuilder builder) {
        builder.append("&nbsp;&nbsp;");
        builder.append(HtmlPrintHelper.printMethod("Author"));
        builder.append(":&nbsp;");
        builder.append(tree.getName());
        builder.append("<br>");
        return super.visitAuthor(tree, builder);
    }

    @Override
    public Void visitParam(ParamTree tree, StringBuilder builder) {
        builder.append("&nbsp;&nbsp;");
        builder.append(HtmlPrintHelper.printMethod("Param"));
        builder.append(":&nbsp;");
        builder.append(HtmlPrintHelper.printVariable(tree.getName().toString()));
        builder.append("&nbsp;-&nbsp;");
        new DocTextScanner().scan(tree.getDescription(), builder);
        builder.append("<br>");
        return super.visitParam(tree, builder);
    }

    @Override
    public Void visitReturn(ReturnTree tree, StringBuilder builder) {
        builder.append("&nbsp;&nbsp;");
        builder.append(HtmlPrintHelper.printMethod("Return"));
        builder.append(":&nbsp;");
        new DocTextScanner().scan(tree.getDescription(), builder);
        builder.append("<br>");
        return super.visitReturn(tree, builder);
    }
}
