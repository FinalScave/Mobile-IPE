package studio.java.base.project.gradle;

import com.rapid.api.Unit;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.Rapid;

import studio.java.api.project.JavaProject;

import org.codehaus.groovy.antlr.AntlrASTProcessor;
import org.codehaus.groovy.antlr.GroovySourceAST;
import org.codehaus.groovy.antlr.treewalker.SourceCodeTraversal;
import org.codehaus.groovy.antlr.treewalker.Visitor;

import java.io.File;

public class SettingGradleVisitor extends ProjectGradleVisitor {

    public SettingGradleVisitor(JavaProject project) {
        super(project);
    }

    @Override
    public void visitMethodCall(GroovySourceAST t, int visit) {
        if ("include".equals(t.childAt(0).getText()) && visit == 1) {
            Visitor visitor = new IncludeProjectVisitor();
            AntlrASTProcessor processor = new SourceCodeTraversal(visitor);
            processor.process(t);
        }
    }

    class IncludeProjectVisitor extends GradleVisitor {

        @Override
        public void visitStringLiteral(GroovySourceAST t, int visit) {
            if (visit == 1) {
                addSubProject(t.getText());
            }
        }

        private void addSubProject(String path) {
            String projectPath = getRealPath(project, path);
            File projectDir = new File(projectPath);
            if (!projectDir.exists()) {
                throw new RuntimeException("project '" + projectPath + "' not exists");
            }
            ProjectFramework projectFramework = Rapid.getInstance().getFramework(Unit.Keys.PROJECT);
            ProjectManager<?> manager = projectFramework.getActiveManager();
            JavaProject subProject = (JavaProject) manager.newProject();
            subProject.setProjectDir(projectDir);
            project.addSubProject(subProject);
            subProject.setParent(project);
            subProject.setLogger(project.getLogger());
        }
    }
}
