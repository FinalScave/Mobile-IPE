package studio.java.base.lang.java.engine.action;

import studio.java.base.lang.java.engine.rewrite.impl.AddException;
import studio.java.base.lang.java.engine.rewrite.impl.AddImport;
import studio.java.base.lang.java.engine.rewrite.impl.AddSuppressWarningAnnotation;
import studio.java.base.lang.java.engine.rewrite.impl.ConvertFieldToBlock;
import studio.java.base.lang.java.engine.rewrite.impl.ConvertVariableToStatement;
import studio.java.base.lang.java.engine.rewrite.impl.CreateMissingMethod;
import studio.java.base.lang.java.engine.rewrite.impl.GenerateRecordConstructor;
import studio.java.base.lang.java.engine.rewrite.impl.ImplementAbstractMethods;
import studio.java.base.lang.java.engine.rewrite.impl.RemoveClass;
import studio.java.base.lang.java.engine.rewrite.impl.RemoveException;
import studio.java.base.lang.java.engine.rewrite.impl.RemoveMethod;
import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.find.FindTypeDeclarationAt;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.action.CodeActionContext;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.framework.vfs.local.LocalVirtualFile;

public class QuickfixCodeActionMaker extends CodeActionMaker {

    public QuickfixCodeActionMaker(CompilerService compiler) {
        super(compiler);
    }

    public List<CodeAction> codeActions(DocumentRange documentRange, CodeActionContext context) {
        if (context == null) {
            return null;
        }
        List<Diagnostic> diagnostics = context.diagnostics;
        if (diagnostics == null) {
            return null;
        }
        LOG.info(String.format("Check %d diagnostics for quick fixes...", diagnostics.size()));
        long started = System.currentTimeMillis();
        File file = ((LocalVirtualFile) documentRange.virtualFile).getPhysicalFile();
        try (CompileTask task = compiler.compile(file)) {
            List<CodeAction> actions = new ArrayList<CodeAction>();
            for (Diagnostic d : diagnostics) {
                List<CodeAction> newActions = codeActionForDiagnostic(task, file, d);
                actions.addAll(newActions);
            }
            long elapsed = System.currentTimeMillis() - started;
            LOG.info(String.format("...created %d quick fixes in %d ms", actions.size(), elapsed));
            return actions;
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return new ArrayList<>(0);
    }

    private List<CodeAction> codeActionForDiagnostic(CompileTask task, File file, Diagnostic d) {
        List<CodeAction> result = new ArrayList<>();
        switch (d.code) {
            case "unused_local":
                ConvertVariableToStatement toStatement = new ConvertVariableToStatement(file, findPosition(task, d.range.start));
                result.add(createAction("删除定义", toStatement));
            case "unused_field":
                ConvertFieldToBlock toBlock = new ConvertFieldToBlock(file, findPosition(task, d.range.start));
                result.add(createAction("转换为局部变量", toBlock));
            case "unused_class":
                RemoveClass removeClass = new RemoveClass(file, findPosition(task, d.range.start));
                result.add(createAction("移除当前类", removeClass));
            case "unused_method":
                MethodPtr unusedMethod = findMethod(task, d.range);
                RemoveMethod removeMethod = new RemoveMethod(
                        unusedMethod.className, unusedMethod.methodName, unusedMethod.erasedParameterTypes);
                result.add(createAction("移除当前方法", removeMethod));
            case "unused_throws":
                CharSequence shortExceptionName = extractRange(task, d.range);
                String notThrown = extractNotThrownExceptionName(d.message);
                MethodPtr methodWithExtraThrow = findMethod(task, d.range);
                RemoveException removeThrow = new RemoveException(
                        methodWithExtraThrow.className,
                        methodWithExtraThrow.methodName,
                        methodWithExtraThrow.erasedParameterTypes,
                        notThrown);
                result.add(createAction("移除 '" + shortExceptionName + "'", removeThrow));
            case "compiler.warn.unchecked.call.mbr.of.raw.type":
                MethodPtr warnedMethod = findMethod(task, d.range);
                AddSuppressWarningAnnotation suppressWarning = new AddSuppressWarningAnnotation(
                        warnedMethod.className, warnedMethod.methodName, warnedMethod.erasedParameterTypes);
                result.add(createAction("忽略 'unchecked' 警告", suppressWarning));
            case "compiler.err.unreported.exception.need.to.catch.or.throw":
                MethodPtr needsThrow = findMethod(task, d.range);
                String exceptionName = extractExceptionName(d.message);
                AddException addThrows = new AddException(
                        needsThrow.className,
                        needsThrow.methodName,
                        needsThrow.erasedParameterTypes,
                        exceptionName);
                result.add(createAction("添加 'throws'", addThrows));
            case "compiler.err.cant.resolve.location":
                CharSequence simpleName = extractRange(task, d.range);
                for (String qualifiedName : compiler.publicTopLevelTypes()) {
                    if (qualifiedName.endsWith("." + simpleName)) {
                        String title = "导入 '" + qualifiedName + "'";
                        AddImport addImport = new AddImport(file, qualifiedName);
                        result.add(createAction(title, addImport));
                    }
                }
            case "compiler.err.var.not.initialized.in.default.constructor":
                String needsConstructor = findClassNeedingConstructor(task, d.range);
                if (needsConstructor == null) return Collections.emptyList();
                GenerateRecordConstructor generateConstructor = new GenerateRecordConstructor(needsConstructor);
                result.add(createAction("生成构造器", generateConstructor));
            case "compiler.err.does.not.override.abstract":
                ClassTree missingAbstracts = findClassTree(task, d.range);
                ImplementAbstractMethods implementAbstracts = new ImplementAbstractMethods(file, missingAbstracts);
                result.add(createAction("实现抽象方法", implementAbstracts));
            case "compiler.err.cant.resolve.location.args":
                CreateMissingMethod missingMethod = new CreateMissingMethod(file, findPosition(task, d.range.start));
                result.add(createAction("创建缺失方法", missingMethod));
        }
        return result;
    }

    private int findPosition(CompileTask task, Position position) {
        LineMap lines = task.root().getLineMap();
        return (int) lines.getPosition(position.line + 1, position.character + 1);
    }

    private String findClassNeedingConstructor(CompileTask task, Range range) {
        ClassTree type = findClassTree(task, range);
        if (type == null || hasConstructor(task, type)) return null;
        return qualifiedName(task, type);
    }

    private String findClass(CompileTask task, Range range) {
        ClassTree type = findClassTree(task, range);
        if (type == null) return null;
        return qualifiedName(task, type);
    }

    private ClassTree findClassTree(CompileTask task, Range range) {
        long position = task.root().getLineMap().getPosition(range.start.line + 1, range.start.character + 1);
        return new FindTypeDeclarationAt(task.task).scan(task.root(), position);
    }

    private String qualifiedName(CompileTask task, ClassTree tree) {
        Trees trees = Trees.instance(task.task);
        TreePath path = trees.getPath(task.root(), tree);
        TypeElement type = (TypeElement) trees.getElement(path);
        return type.getQualifiedName().toString();
    }

    private boolean hasConstructor(CompileTask task, ClassTree type) {
        for (Tree member : type.getMembers()) {
            if (member instanceof MethodTree) {
                MethodTree method = (MethodTree) member;
                if (isConstructor(task, method)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isConstructor(CompileTask task, MethodTree method) {
        return method.getName().contentEquals("<init>") && !synthentic(task, method);
    }

    private boolean synthentic(CompileTask task, MethodTree method) {
        return Trees.instance(task.task).getSourcePositions().getStartPosition(task.root(), method) != -1;
    }

    private MethodPtr findMethod(CompileTask task, Range range) {
        Trees trees = Trees.instance(task.task);
        long position = task.root().getLineMap().getPosition(range.start.line + 1, range.start.character + 1);
        MethodTree tree = new FindMethodDeclarationAt(task.task).scan(task.root(), position);
        TreePath path = trees.getPath(task.root(), tree);
        ExecutableElement method = (ExecutableElement) trees.getElement(path);
        return new MethodPtr(task.task, method);
    }

    class MethodPtr {
        String className, methodName;
        String[] erasedParameterTypes;

        MethodPtr(JavacTask task, ExecutableElement method) {
            Types types = task.getTypes();
            TypeElement parent = (TypeElement) method.getEnclosingElement();
            className = parent.getQualifiedName().toString();
            methodName = method.getSimpleName().toString();
            erasedParameterTypes = new String[method.getParameters().size()];
            for (int i = 0; i < erasedParameterTypes.length; i++) {
                VariableElement param = method.getParameters().get(i);
                TypeMirror type = param.asType();
                TypeMirror erased = types.erasure(type);
                erasedParameterTypes[i] = erased.toString();
            }
        }
    }

    private static final Pattern NOT_THROWN_EXCEPTION = Pattern.compile("^'((\\w+\\.)*\\w+)' is not thrown");

    private String extractNotThrownExceptionName(String message) {
        Matcher matcher = NOT_THROWN_EXCEPTION.matcher(message);
        if (!matcher.find()) {
            LOG.warning(String.format("`%s` doesn't match `%s`", message, NOT_THROWN_EXCEPTION));
            return "";
        }
        return matcher.group(1);
    }

    private static final Pattern UNREPORTED_EXCEPTION = Pattern.compile("未报告的异常错误((\\w+\\.)*\\w+)");

    private String extractExceptionName(String message) {
        Matcher matcher = UNREPORTED_EXCEPTION.matcher(message);
        if (!matcher.find()) {
            LOG.warning(String.format("`%s` doesn't match `%s`", message, UNREPORTED_EXCEPTION));
            return "";
        }
        return matcher.group(1);
    }

    private CharSequence extractRange(CompileTask task, Range range) {
        CharSequence contents;
        try {
            contents = task.root().getSourceFile().getCharContent(true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int start = (int) task.root().getLineMap().getPosition(range.start.line + 1, range.start.character + 1);
        int end = (int) task.root().getLineMap().getPosition(range.end.line + 1, range.end.character + 1);
        return contents.subSequence(start, end);
    }

    private static final Logger LOG = Logger.getLogger("main");
}
