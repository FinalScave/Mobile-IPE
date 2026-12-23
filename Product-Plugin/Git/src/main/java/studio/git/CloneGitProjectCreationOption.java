package studio.git;

import android.view.View;
import android.widget.Toast;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog;
import com.rapid.android.ui.widget.dialog.BottomFormDialog;
import com.rapid.android.ui.widget.input.RapidFormView;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.ext.plugin.PluginObject;
import com.rapid.api.framework.common.credential.Credential;
import com.rapid.api.framework.common.credential.CredentialAttrs;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.api.framework.project.primary.ProjectCreationOption;
import com.rapid.api.project.preview.MigrateException;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.PasswordFormInput;
import com.rapid.util.file.FileUtils;

import org.eclipse.jgit.lib.EmptyProgressMonitor;

import java.io.File;

import studio.git.lib.GitHelper;
import studio.git.model.GitConfig;
import studio.git.model.InputKeys;

public class CloneGitProjectCreationOption extends PluginObject implements ProjectCreationOption {
    @Override
    public String getName() {
        return getString(R.string.option_create_project_clone_git);
    }

    @Override
    public void gotoCreateProject() {
        RapidFormView formView = new RapidFormView(getActivity());
        Form form = new Form();
        form.addInput(new FormInput("url", "仓库URL", "请输入需要克隆的仓库地址URL"));
        form.addInput(new FormInput("projectName", "新建工程名称（可留空）", "请输入克隆后新建的工程名称，留空则根据仓库自动创建"));
        formView.setForm(form);

        QiBottomDialog dialog = QiBottomDialog.make(getActivity());
        dialog.setTitle(R.string.dialog_title_clone_git);
        dialog.setContentView(formView);
        dialog.setPositiveButton(R.string.dialog_button_clone_git_pos, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                formView.collectUserInput(null);
                String url = form.getInput("url").getStringValue();
                if (url.isEmpty()) {
                    Toast.makeText(getActivity(), R.string.tip_clone_git_url_empty, Toast.LENGTH_SHORT).show();
                    return;
                }
                String projectName = form.getInput("projectName").getStringValue();
                if (projectName.isEmpty()) {
                    projectName = null;
                }
                cloneProject(url, projectName, null);
                dialog.dismiss();
            }
        });
    }

    /**
     * 克隆仓库
     *
     * @param url         仓库地址
     * @param projectName 项目名称
     * @param credential  账号信息 注: 可为空
     */
    private void cloneProject(String url, final String projectName, Credential credential) {
        QiLoadingDialog dialog = QiLoadingDialog.make(getActivity());
        dialog.setTitle(R.string.dialog_title_cloning_git);
        dialog.setCancelable(false);
        String text = getString(R.string.dialog_content_cloning_git, url);
        dialog.setTipText(text);
        BackgroundTask.getInstance().execute(() -> {
            String targetProjectName = projectName;
            if (targetProjectName == null || targetProjectName.isBlank()) {
                targetProjectName = getProjectNameFromUrl(url);
            }
            String projectPath = getSystemPath().getPublicPath(PublicPath.PROJECTS)
                    + File.separator + targetProjectName;
            if (new File(projectPath).exists()) {
                dialog.dismiss();
                runUI(() -> {
                    Toast.makeText(getActivity(), R.string.tip_clone_git_fail, Toast.LENGTH_SHORT).show();
                });
                return;
            }
            try {
                if (credential != null) {
                    GitHelper.clone(url, projectPath, credential.username, credential.password,
                            new InternalCloneProjectProgressMonitor(dialog, text));
                } else {
                    GitHelper.clone(url, projectPath, new InternalCloneProjectProgressMonitor(dialog, text));
                }
                successClone(dialog, projectPath, credential);
            } catch (Exception e) { // 注: 捕获Exception是为了防止未知异常导致LoadingDialog无法关闭
                FileUtils.delete(projectPath); // 注: 克隆失败需要删除GIT遗留文件
                if (credential != null) {
                    failClone(dialog);
                } else {
                    dialog.dismiss();
                    tryCloneProjectWithAuth(url, projectName);
                }
            }
        });
    }

    /**
     * 尝试使用账号密码克隆仓库
     *
     * @param projectName 项目名称
     * @param url         仓库地址
     */
    private void tryCloneProjectWithAuth(String url, String projectName) {
        runUI(() -> {
            BottomFormDialog dialog = BottomFormDialog.make(getActivity());
            dialog.setTitle(R.string.dialog_title_account_config);
            dialog.setPositiveButton(R.string.dialog_button_cloning_ok, group -> {
                String username = group.getInput(InputKeys.GIT_USERNAME).getStringValue();
                String password = group.getInput(InputKeys.GIT_PASSWORD).getStringValue();
                Credential credential = new Credential(username, password);
                cloneProject(url, projectName, credential);
                dialog.dismiss();
            });
            dialog.setOnCancelListener(v -> {
                Toast.makeText(getActivity(), R.string.tip_clone_git_fail, Toast.LENGTH_SHORT).show();
            });
            Form messages = new Form();
            // 用户名输入
            messages.addInput(
                    new FormInput(
                            FormInput.Kind.STRING,
                            InputKeys.GIT_USERNAME,
                            getString(R.string.config_git_user),
                            getString(R.string.config_git_user_desc),
                            ""
                    )
            );
            // 密码输入
            messages.addInput(
                    new PasswordFormInput(FormInput.Kind.STRING,
                            InputKeys.GIT_PASSWORD,
                            getString(R.string.config_git_password),
                            getString(R.string.config_git_password_desc),
                            ""
                    )
            );
            dialog.setForm(messages);
        });
    }

    private void failClone(QiLoadingDialog dialog) {
        runUI(() -> {
            dialog.dismiss();
            Toast.makeText(getActivity(), R.string.tip_clone_git_fail, Toast.LENGTH_SHORT).show();
        });
    }

    private void successClone(QiLoadingDialog dialog, String path, Credential credential) {
        File sourceDir = new File(path);
        try {
            ProjectPreview migrated = getProjectFramework().migrateProject(sourceDir, sourceDir);
            runUI(() -> {
                Toast.makeText(
                        getActivity(),
                        getString(R.string.tip_project_identify_success, migrated.getType()),
                        Toast.LENGTH_SHORT
                ).show();
                getProjectFramework().addProjectPreview(migrated);
            });
        } catch (MigrateException e) {
            //
        }
        if (credential != null) {
            CredentialManager manager = Platform.getCredentialManager();
            CredentialAttrs attrs = manager.createAttrs(GitConfig.class, GitConfig.KEY);
            manager.set(attrs, credential);
        }
        runUI(dialog::dismiss);
    }

    private String getProjectNameFromUrl(String url) {
        int index = url.lastIndexOf('/');
        String name = url.substring(index + 1);
        index = name.indexOf('.');
        if (index != -1) {
            name = name.substring(0, index);
        }
        return name;
    }

    private class InternalCloneProjectProgressMonitor extends EmptyProgressMonitor {
        private String title;
        private int totalWork;
        private int completedWork;
        private final QiLoadingDialog loadingDialog;
        private final String url;

        public InternalCloneProjectProgressMonitor(QiLoadingDialog loadingDialog, String url) {
            this.loadingDialog = loadingDialog;
            this.url = url;
        }

        @Override
        public void beginTask(String title, int totalWork) {
            this.title = title;
            this.totalWork = totalWork;
            completedWork = 0;
        }

        @Override
        public void update(int completed) {
            if (completed == 1) {
                completedWork++;
            }
            runUI(() -> {
                loadingDialog.setTipText(url + "\n" + title + "(" + completedWork + "/" + totalWork + ")");
            });
        }
    }
}
