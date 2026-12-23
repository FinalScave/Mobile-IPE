package studio.java.compiler8;

import com.rapid.api.project.toolchain.java.JavacParams;
import com.rapid.toolchain.java.BaseJavaCompiler;
import com.rapid.toolchain.java.JavacOutputLogger;
import com.sun.tools.javac.main.Main;

import java.io.IOException;
import java.io.PrintWriter;

public class SunJdk8Compiler extends BaseJavaCompiler {
    @Override
    public String getCompilerVersion() {
        return "1.8";
    }

    @Override
    public boolean compile(JavacParams params, OnExecutionCallback callback) {
        String[] args = toJavacArgs(params).toArray(new String[0]);
        JavacOutputLogger logger = new JavacOutputLogger(callback);
        Main.Result result = new Main("javac", new PrintWriter(logger, true)).compile(args);
        try {
            logger.close();
        } catch (IOException ignore) {
        }
        return result.isOK();
    }
}
