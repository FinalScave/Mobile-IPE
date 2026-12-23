package studio.java.android.event;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.lang.engine.baseModel.DocumentContentChange;
import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.util.file.FileTreeWalker;
import com.rapid.util.file.FileUtils;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.event.AbstractEvent;

import java.io.File;
import java.io.IOException;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.resources.LinkResourcesTask;
import studio.java.api.project.JavaProject;
import studio.java.base.lang.java.compiler.file.JavaFileStore;

public class CheckResModifyEvent extends AbstractEvent implements WindowEvent {
    @Override
    public void onWindowCreate(Window window, VirtualFile virtualFile) {

    }

    @Override
    public void onWindowAdd(Window window) {

    }

    @Override
    public void onWindowSelect(Window window) {

    }

    @Override
    public void onWindowRemove(Window window) {

    }

    @Override
    public void onSave(Windows windows, boolean projectIsClosed) {
        for (Window window : windows.getWindowList()) {
            VirtualFile virtualFile = window.getVirtualFile();
            if (!(virtualFile instanceof LocalVirtualFile)) {
                continue;
            }
            File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();
            String path = file.getPath();
            if (path.contains("src/main/res")) {
                reLinkResources();
                return;
            }
        }
    }

    private void reLinkResources() {
        AndroidProject rootProject = (AndroidProject) Platform.getProject();
        rootProject.accept(project -> {
            if (((AndroidProject) project).isAppModule()) {
                linkProject(project);
            }
        });
    }

    private void linkProject(JavaProject project) {
        TaskExecutor executor = new DefaultTaskExecutor(project, project.getLogger());
        executor.setProjectVariant(project.getVariant());
        Task task = project.getTasks().getTask(LinkResourcesTask.ID);
        executor.execute(task, (state, executionTimeMs) -> {
            if (state == ExecutorResult.SUCCESS) {
                File file = new File(task.getIntermediatePath());
                FileTreeWalker.walk(file, new FileTreeWalker.FileTreeVisitor() {
                    @Override
                    public int preVisitDirectory(File dir) {
                        return FileTreeWalker.FileVisitResult.CONTINUE;
                    }

                    @Override
                    public int visitFile(File file) {
                        if (file.getName().endsWith(".java")) {
                            try {
                                DocumentContentChange params = new DocumentContentChange();
                                params.newText = FileUtils.readFile(file);
                                params.virtualFile = new LocalVirtualFile(file);
                                JavaFileStore.change(params);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        return FileTreeWalker.FileVisitResult.CONTINUE;
                    }
                });
            }
        });
    }
}
