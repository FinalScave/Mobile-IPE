package studio.java.android.project.gradle;

import studio.java.android.project.AndroidProject;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.LibraryDependency;
import studio.java.api.project.dependency.MavenDependency;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.file.FileCollection;
import studio.java.api.project.file.FileTree;
import studio.java.base.project.dependency.LibraryDependencyImpl;
import studio.java.base.project.dependency.MavenDependencyImpl;
import studio.java.base.project.dependency.ProjectDependencyImpl;
import studio.java.base.project.file.SimpleFilePatterns;

import org.codehaus.groovy.antlr.AntlrASTProcessor;
import org.codehaus.groovy.antlr.GroovySourceAST;
import org.codehaus.groovy.antlr.parser.GroovyTokenTypes;
import org.codehaus.groovy.antlr.treewalker.SourceCodeTraversal;
import org.codehaus.groovy.antlr.treewalker.Visitor;
import org.codehaus.groovy.antlr.treewalker.VisitorAdapter;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;

import java.util.ArrayList;
import java.util.List;

import groovyjarjarantlr.collections.AST;

public class AndroidBuildGradleVisitor extends AndroidGradleVisitor {

    public AndroidBuildGradleVisitor(AndroidProject project) {
        super(project);
    }

    @Override
    public void visitMethodCall(GroovySourceAST t, int visit) {
        if ("dependencies".equals(t.childAt(0).getText())) {
            Visitor visitor = new DependenciesClosureVisitor();
            AntlrASTProcessor processor = new SourceCodeTraversal(visitor);
            processor.process(t.childAt(1));
        } else if ("defaultConfig".equals(t.childAt(0).getText())) {
            Visitor visitor = new DefaultConfigClosureVisitor();
            AntlrASTProcessor processor = new SourceCodeTraversal(visitor);
            processor.process(t.childAt(1));
        }
    }

    protected void addMavenDependency(String gav, DependencyScope scope) {
        String[] sliced = gav.split(":");
        if (sliced.length >= 2 && sliced.length <= 3) {
            String group = sliced[0];
            String artifactId = sliced[1];
            String version = null;
            String type = "jar";
            if (sliced.length >= 3) {
                int idx = sliced[2].indexOf('@');
                if (idx != -1) {
                    version = sliced[2].substring(0, idx);
                    type = sliced[2].substring(idx + 1);
                } else {
                    version = sliced[2];
                }
            }
            MavenDependency mavenDependency = new MavenDependencyImpl(
                    new Dependency(
                            new DefaultArtifact(group, artifactId, type, version), scope.getScope()
                    )
                    , scope);
            project.getDependencyHandler().addDependency(mavenDependency);
        } else {
            throw new RuntimeException("maven dependency format error");
        }
    }

    protected void addFiles(String path, DependencyScope scope) {
        FileCollection collection = project.files(getRealPath(project, path));
        LibraryDependency dependency = new LibraryDependencyImpl(collection, scope);
        project.getDependencyHandler().addDependency(dependency);
    }

    protected void addFileTree(String dir, Iterable<String> includes, DependencyScope scope) {
        FileTree fileTree = project.fileTree(dir);
        if (includes != null) {
            SimpleFilePatterns patterns = new SimpleFilePatterns();
            for (String include : includes) {
                if (include.charAt(0) == '*') {
                    include = "." + include;
                }
                patterns.include(include);
            }
            fileTree = fileTree.match(patterns);
        }
        LibraryDependency dependency = new LibraryDependencyImpl(fileTree, scope);
        project.getDependencyHandler().addDependency(dependency);
    }

    protected void addProjectDependency(String path, DependencyScope scope) {
        JavaProject rootProject = project.getRootProject();
        String projectPath = getRealPath(project, path);
        JavaProject subProject = rootProject.findProjectByPath(projectPath);
        if (subProject == null) {
            throw new RuntimeException("Cannot find project '" + path + "'");
        }
        ProjectDependency dependency = new ProjectDependencyImpl(subProject, scope);
        project.getDependencyHandler().addDependency(dependency);
    }

    class DependenciesClosureVisitor extends VisitorAdapter {
        @Override
        public void visitMethodCall(GroovySourceAST t, int visit) {
            if (visit == 1) {
                DependencyScope scope = null;
                String text = t.childAt(0).getText();
                if ("implementation".equals(text)) {
                    scope = DependencyScope.IMPLEMENTATION;
                } else if ("api".equals(text) || "compile".equals(text)) {
                    scope = DependencyScope.API;
                } else if ("compileOnly".equals(text)) {
                    scope = DependencyScope.COMPILE_ONLY;
                }
                if (scope != null) {
                    AST drd = t.getFirstChild().getNextSibling().getFirstChild();
                    if (drd.getType() == GroovyTokenTypes.STRING_LITERAL) {
                        addMavenDependency(drd.getText(), scope);
                    } else {
                        Visitor directVisitor = new DependencyMethodVisitor(scope);
                        AntlrASTProcessor processor = new SourceCodeTraversal(directVisitor);
                        processor.process(t.childAt(1));
                    }
                }
            }
        }
    }

    class DependencyMethodVisitor extends VisitorAdapter {
        private DependencyScope scope;

        public DependencyMethodVisitor(DependencyScope scope) {
            this.scope = scope;
        }

        @Override
        public void visitMethodCall(GroovySourceAST t, int visit) {
            if (visit == 1) {
                String text = t.getFirstChild().getText();
                if ("project".equals(text)) {
                    AST drdd = t.getFirstChild().getNextSibling().getFirstChild().getFirstChild();
                    if (drdd.getType() == GroovyTokenTypes.STRING_LITERAL) {
                        if ("path".equals(drdd.getText())) {
                            Visitor directVisitor = new DependencyProjectPathVisitor(scope);
                            AntlrASTProcessor processor = new SourceCodeTraversal(directVisitor);
                            processor.process(t);
                        } else {
                            addProjectDependency(drdd.getText(), scope);
                        }
                    }
                } else if ("files".equals(text)) {
                    Visitor directVisitor = new DependencyFilesVisitor(scope);
                    AntlrASTProcessor processor = new SourceCodeTraversal(directVisitor);
                    GroovySourceAST ast = t.childAt(1);
                    processor.process(ast);
                } else if ("fileTree".equals(text)) {
                    DependencyFileTreeVisitor fileTreeVisitor = new DependencyFileTreeVisitor();
                    AntlrASTProcessor processor = new SourceCodeTraversal(fileTreeVisitor);
                    GroovySourceAST ast = t.childAt(1);
                    processor.process(ast);
                    addFileTree(fileTreeVisitor.dir, fileTreeVisitor.includes, scope);
                }
            }
        }
    }

    class DependencyProjectPathVisitor extends VisitorAdapter {
        private DependencyScope scope;

        public DependencyProjectPathVisitor(DependencyScope scope) {
            this.scope = scope;
        }

        @Override
        public void visitLabeledArg(GroovySourceAST t, int visit) {
            if (visit == 1) {
                String text = t.childAt(0).getText();
                if ("path".equals(text)) {
                    AST drd = t.getFirstChild().getNextSibling().getFirstChild();
                    addProjectDependency(drd.getText(), scope);
                }
            }
        }
    }

    class DependencyFilesVisitor extends VisitorAdapter {
        private DependencyScope scope;

        public DependencyFilesVisitor(DependencyScope scope) {
            this.scope = scope;
        }

        @Override
        public void visitStringLiteral(GroovySourceAST t, int visit) {
            if (visit == 1) {
                addFiles(t.getText(), scope);
            }
        }
    }

    class DependencyFileTreeVisitor extends VisitorAdapter {
        private String dir;
        private Iterable<String> includes;

        @Override
        public void visitLabeledArg(GroovySourceAST t, int visit) {
            if (visit == 1) {
                String text = t.childAt(0).getText();
                if ("dir".equals(text)) {
                    AST drd = t.getFirstChild().getNextSibling().getFirstChild();
                    this.dir = drd.getText();
                } else if ("include".equals(text)) {
                    AST drd = t.getFirstChild().getNextSibling().getFirstChild();
                    FileTreeIncludeVisitor includeVisitor = new FileTreeIncludeVisitor();
                    AntlrASTProcessor processor = new SourceCodeTraversal(includeVisitor);
                    processor.process(drd);
                    this.includes = includeVisitor.includes;
                }
            }
        }
    }

    class FileTreeIncludeVisitor extends VisitorAdapter {
        List<String> includes = new ArrayList<>();

        @Override
        public void visitStringLiteral(GroovySourceAST t, int visit) {
            if (visit == 1) {
                includes.add(t.getText());
            }
        }
    }

    class DefaultConfigClosureVisitor extends VisitorAdapter {
        @Override
        public void visitMethodCall(GroovySourceAST t, int visit) {
            if (visit == 1) {
                String text = t.childAt(0).getText();
                AST drd = t.getFirstChild().getNextSibling().getFirstChild();
                if ("applicationId".equals(text)) {
                    project.defaultConfigModel.applicationId = drd.getText();
                } else if ("minSdkVersion".equals(text) || "minSdk".equals(text)) {
                    if (drd.getType() == GroovyTokenTypes.NUM_INT) {
                        project.defaultConfigModel.minSdkVersion = Integer.parseInt(drd.getText());
                    }
                } else if ("targetSdkVersion".equals(text) || "targetSdk".equals(text)) {
                    if (drd.getType() == GroovyTokenTypes.NUM_INT) {
                        project.defaultConfigModel.targetSdkVersion = Integer.parseInt(drd.getText());
                    }
                } else if ("maxSdkVersion".equals(text) || "maxSdk".equals(text)) {
                    if (drd.getType() == GroovyTokenTypes.NUM_INT) {
                        project.defaultConfigModel.maxSdkVersion = Integer.parseInt(drd.getText());
                    }
                } else if ("versionCode".equals(text)) {
                    if (drd.getType() == GroovyTokenTypes.NUM_INT) {
                        project.defaultConfigModel.versionCode = Integer.parseInt(drd.getText());
                    }
                } else if ("versionName".equals(text)) {
                    project.defaultConfigModel.versionName = drd.getText();
                }
            }
        }
    }
}