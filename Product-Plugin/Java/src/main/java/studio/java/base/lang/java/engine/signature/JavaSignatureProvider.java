package studio.java.base.lang.java.engine.signature;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.signature.ParameterInfo;
import com.rapid.api.lang.engine.signature.SignatureInfo;
import com.rapid.api.lang.engine.signature.SignatureProvider;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.util.function.Predicate;
import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.element.VariableElement;
import org.openjdk.javax.lang.model.type.ArrayType;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ErrorType;
import org.openjdk.javax.lang.model.type.PrimitiveType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.type.TypeVariable;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ExpressionTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.MethodInvocationTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.NewClassTree;
import org.openjdk.source.tree.Scope;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;
import studio.java.base.lang.java.engine.completion.ScopeHelper;
import studio.java.base.lang.java.util.find.FindHelper;
import studio.java.base.lang.java.engine.hover.ShortTypePrinter;

public class JavaSignatureProvider extends JavaProvider implements SignatureProvider {
    public JavaSignatureProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public boolean shouldTrigger(String insertedText) {
        return false;
    }

    @Override
    public SignatureHelp signatureHelp(DocumentPosition documentPosition, CancellationToken token) {
        int line = documentPosition.position.line + 1;
        int column = documentPosition.position.character + 1;
        File file = ((LocalVirtualFile) documentPosition.virtualFile).getPhysicalFile();

        try (CompileTask task = context.compiler().compile(file)) {
            long cursor = task.root().getLineMap().getPosition(line, column);
            TreePath path = new FindInvocationAt(task.task).scan(task.root(), cursor);
            if (path == null) return null;
            if (path.getLeaf() instanceof MethodInvocationTree) {
                MethodInvocationTree invoke = (MethodInvocationTree) path.getLeaf();
                List<ExecutableElement> overloads = methodOverloads(task, invoke);
                List<SignatureInfo> signatures = new ArrayList<>();
                for (ExecutableElement method : overloads) {
                    if (token.isCancellationRequested) {
                        return null;
                    }
                    SignatureInfo info = info(method);
                    addSourceInfo(task, method, info);
                    addFancyLabel(info);
                    signatures.add(info);
                }
                int activeSignature = activeSignature(task, path, invoke.getArguments(), overloads);
                int activeParameter = activeParameter(task, invoke.getArguments(), cursor);
                return new SignatureHelp(signatures, activeSignature, activeParameter);
            }
            if (path.getLeaf() instanceof NewClassTree) {
                NewClassTree invoke = (NewClassTree) path.getLeaf();
                List<ExecutableElement> overloads = constructorOverloads(task, invoke);
                List<SignatureInfo> signatures = new ArrayList<>();
                for (ExecutableElement method : overloads) {
                    if (token.isCancellationRequested) {
                        return null;
                    }
                    SignatureInfo info = info(method);
                    addSourceInfo(task, method, info);
                    addFancyLabel(info);
                    signatures.add(info);
                }
                int activeSignature = activeSignature(task, path, invoke.getArguments(), overloads);
                int activeParameter = activeParameter(task, invoke.getArguments(), cursor);
                return new SignatureHelp(signatures, activeSignature, activeParameter);
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<ExecutableElement> methodOverloads(CompileTask task, MethodInvocationTree method) {
        if (method.getMethodSelect() instanceof IdentifierTree) {
            IdentifierTree id = (IdentifierTree) method.getMethodSelect();
            return scopeOverloads(task, id);
        }
        if (method.getMethodSelect() instanceof MemberSelectTree) {
            MemberSelectTree select = (MemberSelectTree) method.getMethodSelect();
            return memberOverloads(task, select);
        }
        throw new RuntimeException(method.getMethodSelect().toString());
    }

    private List<ExecutableElement> scopeOverloads(CompileTask task, IdentifierTree method) {
        Trees trees = Trees.instance(task.task);
        TreePath path = trees.getPath(task.root(), method);
        Scope scope = trees.getScope(path);
        List<ExecutableElement> list = new ArrayList<>();
        Predicate<CharSequence> filter = name -> method.getName().contentEquals(name);
        for (Element member : ScopeHelper.scopeMembers(task, scope, filter)) {
            if (member.getKind() == ElementKind.METHOD) {
                list.add((ExecutableElement) member);
            }
        }
        return list;
    }

    private List<ExecutableElement> memberOverloads(CompileTask task, MemberSelectTree method) {
        Trees trees = Trees.instance(task.task);
        TreePath path = trees.getPath(task.root(), method.getExpression());
        boolean isStatic = trees.getElement(path) instanceof TypeElement;
        Scope scope = trees.getScope(path);
        TypeElement type = typeElement(trees.getTypeMirror(path));
        if (type == null) return Collections.emptyList();
        List<ExecutableElement> list = new ArrayList<>();
        for (Element member : task.task.getElements().getAllMembers(type)) {
            if (member.getKind() != ElementKind.METHOD) continue;
            if (!member.getSimpleName().contentEquals(method.getIdentifier())) continue;
            if (isStatic != member.getModifiers().contains(Modifier.STATIC)) continue;
            if (!trees.isAccessible(scope, member, (DeclaredType) type.asType())) continue;
            list.add((ExecutableElement) member);
        }
        return list;
    }

    private TypeElement typeElement(TypeMirror type) {
        if (type instanceof DeclaredType) {
            DeclaredType declared = (DeclaredType) type;
            return (TypeElement) declared.asElement();
        }
        if (type instanceof TypeVariable) {
            TypeVariable variable = (TypeVariable) type;
            return typeElement(variable.getUpperBound());
        }
        return null;
    }

    private List<ExecutableElement> constructorOverloads(CompileTask task, NewClassTree method) {
        Trees trees = Trees.instance(task.task);
        TreePath path = trees.getPath(task.root(), method.getIdentifier());
        Scope scope = trees.getScope(path);
        TypeElement type = (TypeElement) trees.getElement(path);
        List<ExecutableElement> list = new ArrayList<>();
        for (Element member : task.task.getElements().getAllMembers(type)) {
            if (member.getKind() != ElementKind.CONSTRUCTOR) continue;
            if (!trees.isAccessible(scope, member, (DeclaredType) type.asType())) continue;
            list.add((ExecutableElement) member);
        }
        return list;
    }

    private SignatureInfo info(ExecutableElement method) {
        SignatureInfo info = new SignatureInfo();
        info.label = ShortTypePrinter.NO_PACKAGE.print(method.getReturnType()) + " " + method.getSimpleName().toString();
        if (method.getKind() == ElementKind.CONSTRUCTOR) {
            info.label = ShortTypePrinter.NO_PACKAGE.print(method.getReturnType()) + " "
                    + method.getEnclosingElement().getSimpleName().toString();
        }
        info.parameters = parameters(method);
        return info;
    }

    private List<ParameterInfo> parameters(ExecutableElement method) {
        List<ParameterInfo> list = new ArrayList<ParameterInfo>();
        for (VariableElement p : method.getParameters()) {
            list.add(parameter(p));
        }
        return list;
    }

    private ParameterInfo parameter(VariableElement p) {
        ParameterInfo info = new ParameterInfo();
        info.label = ShortTypePrinter.NO_PACKAGE.print(p.asType()) + " " + p.getSimpleName();
        return info;
    }

    private void addSourceInfo(CompileTask task, ExecutableElement method, SignatureInfo info) {
        TypeElement type = (TypeElement) method.getEnclosingElement();
        File file = FindHelper.findSourceFile(type);
        if (file == null) return;
        ParseTask parse = context.compiler().parse(file);
        String className = type.getQualifiedName().toString();
        String methodName = method.getSimpleName().toString();
        String[] erasedParameterTypes = FindHelper.erasedParameterTypes(task, method);
        MethodTree source = FindHelper.findMethod(parse, className, methodName, erasedParameterTypes);
        info.parameters = parametersFromSource(source);
    }

    private void addFancyLabel(SignatureInfo info) {
        StringJoiner join = new StringJoiner(", ");
        for (ParameterInfo p : info.parameters) {
            join.add(p.label);
        }
        info.label = info.label + "(" + join + ")";
    }

    private List<ParameterInfo> parametersFromSource(MethodTree source) {
        List<ParameterInfo> list = new ArrayList<>();
        for (VariableTree p : source.getParameters()) {
            ParameterInfo info = new ParameterInfo();
            info.label = p.getType() + " " + p.getName();
            list.add(info);
        }
        return list;
    }

    private int activeParameter(CompileTask task, List<? extends ExpressionTree> arguments, long cursor) {
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        CompilationUnitTree root = task.root();
        for (int i = 0; i < arguments.size(); i++) {
            long end = pos.getEndPosition(root, arguments.get(i));
            if (cursor <= end) {
                return i;
            }
        }
        return arguments.size();
    }

    private int activeSignature(
            CompileTask task,
            TreePath invocation,
            List<? extends ExpressionTree> arguments,
            List<ExecutableElement> overloads) {
        for (int i = 0; i < overloads.size(); i++) {
            if (isCompatible(task, invocation, arguments, overloads.get(i))) {
                return i;
            }
        }
        return 0;
    }

    private boolean isCompatible(
            CompileTask task,
            TreePath invocation,
            List<? extends ExpressionTree> arguments,
            ExecutableElement overload) {
        if (arguments.size() > overload.getParameters().size()) return false;
        for (int i = 0; i < arguments.size(); i++) {
            ExpressionTree argument = arguments.get(i);
            TypeMirror argumentType = Trees.instance(task.task).getTypeMirror(new TreePath(invocation, argument));
            TypeMirror parameterType = overload.getParameters().get(i).asType();
            if (!isCompatible(task, argumentType, parameterType)) return false;
        }
        return true;
    }

    private boolean isCompatible(CompileTask task, TypeMirror argument, TypeMirror parameter) {
        if (argument instanceof ErrorType) return true;
        if (argument instanceof PrimitiveType) {
            argument = task.task.getTypes().boxedClass((PrimitiveType) argument).asType();
        }
        if (parameter instanceof PrimitiveType) {
            parameter = task.task.getTypes().boxedClass((PrimitiveType) parameter).asType();
        }
        if (argument instanceof ArrayType) {
            if (!(parameter instanceof ArrayType)) return false;
            ArrayType argumentA = (ArrayType) argument;
            ArrayType parameterA = (ArrayType) parameter;
            return isCompatible(task, argumentA.getComponentType(), parameterA.getComponentType());
        }
        if (argument instanceof DeclaredType) {
            if (!(parameter instanceof DeclaredType)) return false;
            argument = task.task.getTypes().erasure(argument);
            parameter = task.task.getTypes().erasure(parameter);
            return argument.toString().equals(parameter.toString());
        }
        return true;
    }
}
