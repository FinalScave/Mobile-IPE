package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class GenerateRecordConstructor implements WorkspaceRewrite {
    final String className;

    public GenerateRecordConstructor(String className) {
        this.className = className;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        LOG.info("Generate default constructor for " + className + "...");
        // TODO this needs to fall back on looking for inner classes and package-private classes
        File file = compiler.findTypeDeclaration(className);
        try (CompileTask task = compiler.compile(file)) {
            TypeElement typeElement = task.task.getElements().getTypeElement(className);
            ClassTree typeTree = Trees.instance(task.task).getTree(typeElement);
            List<VariableTree> fields = fieldsNeedingInitialization(typeTree);
            String parameters = generateParameters(task, fields);
            String initializers = generateInitializers(task, fields);
            StringBuffer buf = new StringBuffer();
            buf.append("\n");
            if (typeTree.getModifiers().getFlags().contains(Modifier.PUBLIC)) {
                buf.append("public ");
            }
            buf.append(simpleName(className))
                    .append("(")
                    .append(parameters)
                    .append(") {\n    ")
                    .append(initializers)
                    .append("\n}");
            String string = buf.toString();
            int indent = EditHelper.indent(task.task, task.root(), typeTree) + 4;
            StringBuilder replacement = new StringBuilder("\n");
            for (int i = 0; i < indent; i++) {
                replacement.append(" ");
            }
            string = string.replaceAll("\n", replacement.toString());
            string = string + "\n\n";
            Position insert = insertPoint(task, typeTree);
            TextEdit[] edits = {new TextEdit(new Range(insert, insert), string)};
            return Collections.singletonMap(file, edits);
        }
    }

    private List<VariableTree> fieldsNeedingInitialization(ClassTree typeTree) {
        List<VariableTree> fields = new ArrayList<VariableTree>();
        for (Tree member : typeTree.getMembers()) {
            if (!(member instanceof VariableTree)) continue;
            VariableTree field = (VariableTree) member;
            if (field.getInitializer() != null) continue;
            Set<Modifier> flags = field.getModifiers().getFlags();
            if (flags.contains(Modifier.STATIC)) continue;
            if (!flags.contains(Modifier.FINAL)) continue;
            fields.add(field);
        }
        return fields;
    }

    private String generateParameters(CompileTask task, List<VariableTree> fields) {
        StringJoiner join = new StringJoiner(", ");
        for (VariableTree f : fields) {
            join.add(extract(task, f.getType()) + " " + f.getName());
        }
        return join.toString();
    }

    private String generateInitializers(CompileTask task, List<VariableTree> fields) {
        StringJoiner join = new StringJoiner("\n    ");
        for (VariableTree f : fields) {
            join.add("this." + f.getName() + " = " + f.getName() + ";");
        }
        return join.toString();
    }

    private CharSequence extract(CompileTask task, Tree typeTree) {
        try {
            CharSequence contents = task.root().getSourceFile().getCharContent(true);
            SourcePositions pos = Trees.instance(task.task).getSourcePositions();
            int start = (int) pos.getStartPosition(task.root(), typeTree);
            int end = (int) pos.getEndPosition(task.root(), typeTree);
            return contents.subSequence(start, end);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String simpleName(String className) {
        int dot = className.lastIndexOf('.');
        if (dot != -1) {
            return className.substring(dot + 1);
        }
        return className;
    }

    private Position insertPoint(CompileTask task, ClassTree typeTree) {
        for (Tree member : typeTree.getMembers()) {
            if (member.getKind() == Tree.Kind.METHOD) {
                MethodTree method = (MethodTree) member;
                if (method.getReturnType() == null) continue;
                LOG.info("...insert constructor before " + method.getName());
                return EditHelper.insertBefore(task.task, task.root(), method);
            }
        }
        LOG.info("...insert constructor at end of class");
        return EditHelper.insertAtEndOfClass(task.task, task.root(), typeTree);
    }

    private static final Logger LOG = Logger.getLogger("main");
}
