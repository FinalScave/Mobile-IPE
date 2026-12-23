package studio.java.base.lang.java.engine.highlight;

import com.rapid.api.component.widget.editor.HighlightToken;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;

import studio.java.base.lang.java.color.JavaHighlightToken;
import studio.java.base.lang.java.compiler.file.JavaFileStore;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;
import org.openjdk.tools.javac.code.Symbol;

import java.io.File;
import java.util.List;

import studio.java.base.lang.java.util.RangeHelper;

public class Colorizer extends TreePathScanner<Void, List<DocumentHighlight>> {
    private final Trees trees;

    Colorizer(JavacTask task) {
        trees = Trees.instance(task);
    }

    private void maybeVariable(List<DocumentHighlight> highlights, Name name) {
        if (name.contentEquals("this") || name.contentEquals("super") || name.contentEquals("class")) {
            return;
        }
        TreePath fromPath = getCurrentPath();
        Element element = trees.getElement(fromPath);
        if (element == null) {
            return;
        }
        ElementKind kind = element.getKind();
        if (kind == ElementKind.FIELD || kind == ElementKind.ENUM_CONSTANT) {
            Range range = find(fromPath, name);
            if (range == Range.NONE) {
                return;
            }
            DocumentHighlight highlight = new DocumentHighlight();
            highlight.range = range;
            highlight.color = JavaHighlightToken.VARIABLE;
            if (element.getModifiers().contains(Modifier.STATIC)) {
                highlight.bold = true;
                highlight.italic = true;
            }
            Symbol.VarSymbol symbol = (Symbol.VarSymbol) element;
            if (symbol.isDeprecated()) {
                highlight.strikeThrough = true;
            }
            highlights.add(highlight);
        } else if (kind == ElementKind.LOCAL_VARIABLE || kind == ElementKind.PARAMETER) {
            Range range = find(fromPath, name);
            if (range == Range.NONE) {
                return;
            }
            DocumentHighlight highlight = new DocumentHighlight();
            highlight.range = range;
            highlight.color = JavaHighlightToken.VARIABLE;
            Symbol.VarSymbol symbol = (Symbol.VarSymbol) element;
            if (symbol.isDeprecated()) {
                highlight.strikeThrough = true;
            }
            highlights.add(highlight);
        }
    }

    private void maybeClass(List<DocumentHighlight> highlights, Name name) {
        if (name.contentEquals("this") || name.contentEquals("super") || name.contentEquals("class")) {
            return;
        }
        TreePath fromPath = getCurrentPath();
        Element element = trees.getElement(fromPath);
        if (element == null) {
            return;
        }
        ElementKind kind = element.getKind();
        if (kind == ElementKind.CLASS
                || kind == ElementKind.ENUM
                || kind == ElementKind.TYPE_PARAMETER) {
            Range range = find(fromPath, name);
            if (range == Range.NONE) {
                return;
            }
            DocumentHighlight highlight = new DocumentHighlight();
            highlight.range = range;
            highlight.color = JavaHighlightToken.CLASS;
            Symbol.ClassSymbol symbol = (Symbol.ClassSymbol) element;
            if (symbol.isDeprecated()) {
                highlight.strikeThrough = true;
            }
            if (symbol.getModifiers().contains(Modifier.ABSTRACT) && kind != ElementKind.ANNOTATION_TYPE) {
                highlight.color = JavaHighlightToken.INTERFACE;
            }
            highlights.add(highlight);
        } else if (kind == ElementKind.ANNOTATION_TYPE) {
            Range range = find(fromPath, name);
            if (range == Range.NONE) {
                return;
            }
            DocumentHighlight highlight = new DocumentHighlight();
            highlight.range = range;
            highlight.color = JavaHighlightToken.ANNOTATION;
            highlights.add(highlight);
        } else if (kind == ElementKind.INTERFACE) {
            maybeInterface(highlights, fromPath, name, element);
        }
    }

    private void maybeInterface(List<DocumentHighlight> highlights, TreePath fromPath, Name name, Element element) {
        Range range = find(fromPath, name);
        if (range == Range.NONE) {
            return;
        }
        DocumentHighlight highlight = new DocumentHighlight();
        highlight.range = range;
        highlight.color = JavaHighlightToken.INTERFACE;
        highlight.italic = true;
        Symbol.ClassSymbol symbol = (Symbol.ClassSymbol) element;
        if (symbol.isDeprecated()) {
            highlight.strikeThrough = true;
        }
        highlights.add(highlight);
    }

    private Range find(TreePath path, Name name) {
        return find(path, name.toString());
    }

    private Range find(TreePath path, String name) {
        // Find region containing name
        SourcePositions pos = trees.getSourcePositions();
        CompilationUnitTree root = path.getCompilationUnit();
        Tree leaf = path.getLeaf();
        int start = (int) pos.getStartPosition(root, leaf);
        int end = (int) pos.getEndPosition(root, leaf);
        // Adjust start to remove LHS of declarations and member selections
        if (leaf instanceof MemberSelectTree) {
            MemberSelectTree select = (MemberSelectTree) leaf;
            start = (int) pos.getEndPosition(root, select.getExpression());
        } else if (leaf instanceof VariableTree) {
            VariableTree declaration = (VariableTree) leaf;
            start = (int) pos.getEndPosition(root, declaration.getType());
        }
        // If no position, give up
        if (start == -1 || end == -1) {
            return Range.NONE;
        }
        // Find name inside expression
        File file = new File(root.getSourceFile().toUri());
        String contents = JavaFileStore.contents(file);
        String region = contents.substring(start, end);
        start += region.indexOf(name);
        end = start + name.length();
        return RangeHelper.range(root, start, end);
    }

    @Override
    public Void visitIdentifier(IdentifierTree t, List<DocumentHighlight> highlights) {
        maybeVariable(highlights, t.getName());
        maybeClass(highlights, t.getName());
        return super.visitIdentifier(t, highlights);
    }

    @Override
    public Void visitMemberSelect(MemberSelectTree t, List<DocumentHighlight> highlights) {
        maybeVariable(highlights, t.getIdentifier());
        maybeClass(highlights, t.getIdentifier());
        return super.visitMemberSelect(t, highlights);
    }

    @Override
    public Void visitVariable(VariableTree t, List<DocumentHighlight> highlights) {
        maybeVariable(highlights, t.getName());
        return super.visitVariable(t, highlights);
    }
}
