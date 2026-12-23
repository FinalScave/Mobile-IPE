package studio.java.base.compiler;

import org.openjdk.javax.tools.JavaFileManager;
import org.openjdk.source.util.TaskListener;
import org.openjdk.tools.javac.api.BasicJavacTask;
import org.openjdk.tools.javac.api.MultiTaskListener;
import org.openjdk.tools.javac.file.BaseFileManager;
import org.openjdk.tools.javac.file.CacheFSInfo;
import org.openjdk.tools.javac.file.JavacFileManager;
import org.openjdk.tools.javac.jvm.Target;
import org.openjdk.tools.javac.main.Arguments;
import org.openjdk.tools.javac.main.JavaCompiler;
import org.openjdk.tools.javac.main.Option;
import org.openjdk.tools.javac.platform.PlatformDescription;
import org.openjdk.tools.javac.util.Context;
import org.openjdk.tools.javac.util.Dependencies;
import org.openjdk.tools.javac.util.List;
import org.openjdk.tools.javac.util.Log;
import org.openjdk.tools.javac.util.Options;

import java.io.PrintWriter;
import java.util.Set;

/**
 * 书契平台Java编译器
 */
public final class QiJavaCompiler {
    /**
     * 编译Java源文件
     * @param commands 命令行
     * @param writer 输出
     */
    public static void compile(java.util.List<String> commands, Context context, TaskListener listener, PrintWriter writer) throws Exception {
        String[] strings = commands.toArray(new String[0]);
        compile(strings, context, listener, writer);
    }

    /**
     * 编译Java源文件
     * @param commands 命令行
     * @param writer 输出
     */
    public static void compile(String[] commands, Context context, TaskListener listener, PrintWriter writer) throws Exception {
        if (writer != null) {
            context.put(Log.outKey, writer);
            context.put(Log.errKey, writer);
        }
        if (listener != null) {
            MultiTaskListener multiTaskListener = MultiTaskListener.instance(context);
            multiTaskListener.add(listener);
        }
        JavacFileManager.preRegister(context);
        Arguments arguments = Arguments.instance(context);
        arguments.init("javac", commands);
        Options options = Options.instance(context);
        boolean batchMode = options.isUnset("nonBatchMode") && System.getProperty("nonBatchMode") == null;
        if (batchMode) {
            CacheFSInfo.preRegister(context);
        }
        boolean success = true;
        JavaFileManager fileManager = context.get(JavaFileManager.class);
        if (fileManager instanceof BaseFileManager) {
            ((BaseFileManager) fileManager).setContext(context);
            success &= ((BaseFileManager) fileManager).handleOptions(arguments.getDeferredFileManagerOptions());
        }
        String showClass = options.get("showClass");
        if (showClass != null) {
            if (showClass.equals("showClass")) {
                showClass = "studio.java.base.compiler.QiJavaCompiler";
            }
            System.out.println(showClass);
        }
        success &= arguments.validate();
        if (success) {
            if (options.isSet("debug.completionDeps")) {
                Dependencies.GraphDependencies.preRegister(context);
            }
            Set<List<String>> pluginOpts = arguments.getPluginOpts();
            if (!pluginOpts.isEmpty() || context.get(PlatformDescription.class) != null) {
                BasicJavacTask task = (BasicJavacTask) BasicJavacTask.instance(context);
                task.initPlugins(pluginOpts);
            }
            org.openjdk.tools.javac.util.List<String> targets;
            if (fileManager.isSupportedOption(Option.MULTIRELEASE.primaryName) == 1) {
                Target target = Target.instance(context);
                targets = org.openjdk.tools.javac.util.List.of(target.multiReleaseValue());
                fileManager.handleOption(Option.MULTIRELEASE.primaryName, targets.iterator());
            }

            JavaCompiler compiler = JavaCompiler.instance(context);
            targets = arguments.getDocLintOpts();
            if (!targets.isEmpty()) {
                BasicJavacTask var12 = (BasicJavacTask) BasicJavacTask.instance(context);
                var12.initDocLint(targets);
            }
            compiler.compile(
                    arguments.getFileObjects(),
                    arguments.getClassNames(),
                    null,
                    org.openjdk.tools.javac.util.List.nil()
            );
            if (compiler.errorCount() > 0) {
                throw new RuntimeException("Compile java source files failed!");
            }
        } else {
            throw new RuntimeException("Javac commands error!");
        }
    }
}
