package studio.java.android.project.gradle;

import studio.java.android.project.AndroidProject;
import studio.java.base.project.gradle.GradleProcessor;

import org.codehaus.groovy.antlr.AntlrASTProcessor;
import org.codehaus.groovy.antlr.parser.GroovyLexer;
import org.codehaus.groovy.antlr.parser.GroovyRecognizer;
import org.codehaus.groovy.antlr.treewalker.SourceCodeTraversal;
import org.codehaus.groovy.antlr.treewalker.Visitor;

import java.io.File;
import java.io.FileReader;

import groovyjarjarantlr.collections.AST;

public class AndroidBuildGradleProcessor implements GradleProcessor {
    private AndroidProject project;

    public AndroidBuildGradleProcessor(AndroidProject project) {
        this.project = project;
    }

    @Override
    public void process(File gradleFile) throws Exception {
        FileReader reader = new FileReader(gradleFile);
        GroovyLexer lexer = new GroovyLexer(reader);
        GroovyRecognizer recognizer = GroovyRecognizer.make(lexer);
        recognizer.compilationUnit();
        AST ast = recognizer.getAST();
        Visitor directVisitor = new AndroidBuildGradleVisitor(project);
        AntlrASTProcessor processor = new SourceCodeTraversal(directVisitor);
        processor.process(ast);
    }
}
