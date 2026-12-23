package studio.git;

import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.page.side.ToolPageFactory;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

public class GitToolPageFactory implements ToolPageFactory {

    @Override
    public ToolPage createToolPage(Project project, ProjectManager<?> projectManager) {
        return new GitToolPage();
    }
}
