package studio.java.base.lang.java.compiler;

import studio.java.base.lang.java.compiler.file.JavaFileStore;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.util.Elements;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.javax.tools.Diagnostic;
import org.openjdk.javax.tools.JavaFileObject;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CompileBatch implements AutoCloseable {
    static final int MAX_COMPLETION_ITEMS = 50;

    final JavaCompilerService parent;
    final ReusableCompiler.Borrow borrow;
    /** Indicates the task that requested the compilation is finished with it. */
    boolean closed;

    public final JavacTask task;
    public final Trees trees;
    public final Elements elements;
    final Types types;
    final List<CompilationUnitTree> roots;

    CompileBatch(JavaCompilerService parent, Collection<? extends JavaFileObject> files) {
        this.parent = parent;
        this.borrow = batchTask(parent, files);
        this.task = borrow.task;
        this.trees = Trees.instance(borrow.task);
        this.elements = borrow.task.getElements();
        this.types = borrow.task.getTypes();
        this.roots = new ArrayList<>();
        // Compile all roots
        try {
            for (CompilationUnitTree t : borrow.task.parse()) {
                roots.add(t);
            }
            // The results of borrow.task.analyze() are unreliable when errors are present
            // You can get at `Element` values using `Trees`
            borrow.task.analyze();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * If the compilation failed because javac didn't find some package-private files in source files with different
     * names, list those source files.
     */
    Set<File> needsAdditionalSources() {
        // Check for "class not found errors" that refer to package private classes
        Set<File> addFiles = new HashSet<>();
        for (Diagnostic<? extends JavaFileObject> err : parent.diags) {
            if (!err.getCode().equals("compiler.err.cant.resolve.location")) continue;
            if (!isValidFileRange(err)) continue;
            String className = errorText(err);
            String packageName = packageName(err);
            File location = findPackagePrivateClass(packageName, className);
            if (location != FILE_NOT_FOUND) {
                addFiles.add(location);
            }
        }
        return addFiles;
    }

    private String errorText(Diagnostic<? extends JavaFileObject> err) {
        File file = new File(err.getSource().toUri());
        String contents = JavaFileStore.contents(file);
        int begin = (int) err.getStartPosition();
        int end = (int) err.getEndPosition();
        return contents.substring(begin, end);
    }

    private String packageName(Diagnostic<? extends JavaFileObject> err) {
        File file = new File(err.getSource().toUri());
        return JavaFileStore.packageName(file);
    }

    private static final File FILE_NOT_FOUND = new File("");

    private File findPackagePrivateClass(String packageName, String className) {
        for (File file : JavaFileStore.list(packageName)) {
            Parser parse = Parser.parseFile(file);
            for (Name candidate : parse.packagePrivateClasses()) {
                if (candidate.contentEquals(className)) {
                    return file;
                }
            }
        }
        return FILE_NOT_FOUND;
    }

    @Override
    public void close() {
        closed = true;
    }

    private static ReusableCompiler.Borrow batchTask(
            JavaCompilerService parent, Collection<? extends JavaFileObject> sources) {
        parent.diags.clear();
        List<String> options = options(parent.classPath);
        return parent.compiler.getTask(parent.fileManager, parent.diags::add, options, Collections.emptyList(), sources);
    }

    /** Combine source path or class path entries using the system separator, for example ':' in unix */
    private static String joinPath(Collection<File> classOrSourcePath) {
        StringJoiner joiner = new StringJoiner(File.pathSeparator);
        for (File file : classOrSourcePath) {
            joiner.add(file.getPath());
        }
        return joiner.toString();
    }

    public static boolean useAndroid = false;

    private static List<String> options(Set<File> classPath) {
        List<String> list = new ArrayList<>();
        String classPaths = joinPath(classPath);
        ToolchainService service = Platform.getService(ServiceKeys.TOOLCHAIN);
        if (useAndroid) {
            classPaths += File.pathSeparator + service.getTool(Tool.ANDROID_SDK).getAndroidJarPath();
            classPaths += File.pathSeparator + service.getTool(Tool.ANDROID_SDK).getLambdaCorePath();
        } else {
            classPaths += File.pathSeparator + service.getTool(Tool.JAVA_SDK).getJavaJarPath();
            classPaths += File.pathSeparator + service.getTool(Tool.JAVA_SDK).getLambdaCorePath();
        }
        Collections.addAll(list, "-bootclasspath", classPaths);
        Collections.addAll(list, "-target", "1.8", "-source", "1.8");
        //Collections.addAll(list, "-classpath", classPaths);
        //Collections.addAll(list, "--add-modules", "ALL-MODULE-PATH");
        // Collections.addAll(list, "-verbose");
        Collections.addAll(list, "-proc:none");
        // You would think we could do -Xlint:all,
        // but some lints trigger fatal errors in the presence of parse errors
        Collections.addAll(
                list,
                "-Xlint:cast",
                "-Xlint:deprecation",
                "-Xlint:empty",
                "-Xlint:fallthrough",
                "-Xlint:finally",
                "-Xlint:path",
                "-Xlint:unchecked",
                "-Xlint:varargs",
                "-Xlint:static");
        return list;
    }

    private boolean isValidFileRange(Diagnostic<? extends JavaFileObject> d) {
        return d.getSource().toUri().getScheme().equals("file") && d.getStartPosition() >= 0 && d.getEndPosition() >= 0;
    }
}
