package studio.git;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog;
import com.qiplat.open.ui.widget.item.menu.large.MenuCenterItemView;
import com.qiplat.open.ui.widget.item.setting.QiTextArrowItemView;
import com.rapid.android.ui.widget.dialog.BottomFormDialog;
import com.rapid.api.Platform;
import com.rapid.api.component.page.side.BaseToolPage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;
import com.rapid.api.framework.common.credential.Credential;
import com.rapid.api.framework.common.credential.CredentialAttrs;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.PasswordFormInput;

import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.dircache.DirCache;
import org.eclipse.jgit.dircache.DirCacheEntry;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.Map;

import studio.git.lib.GitHelper;
import studio.git.model.GitConfig;
import studio.git.model.InputKeys;

public class GitToolPage extends BaseToolPage implements ProjectLifecycleEvent {
    public final static String ID_GIT = "git";
    private final static String DEFAULT_BRANCH_NAME = "master";
    private final static String GIT_HELP_URL = "https://www.runoob.com/git/git-workflow.html";

    private QiTextArrowItemView gitInitView;
    private QiTextArrowItemView gitAccountView;
    private QiTextArrowItemView gitOriginView;
    private QiTextArrowItemView localBranchView;
    private QiTextArrowItemView originBranchView;
    private MenuCenterItemView gitCommitView;
    private MenuCenterItemView gitPushView;
    private MenuCenterItemView gitPullView;
    private QiTextArrowItemView gitHelpView;
    private Project project;
    private GitHelper gitHelper;
    private GitConfig gitConfig;
    private CredentialManager credentialManager;
    private CredentialAttrs credentialAttrs;
    private Credential credential;

    @Override
    public String getName() {
        return Platform.getApplicationContext().getString(R.string.title_domain_right_git);
    }

    @Override
    public String getPageId() {
        return ID_GIT;
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_domain_right_git, container, false);
        initOnClick(view);
        return view;
    }

    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.RIGHT;
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        return null;
    }

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {

    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        this.project = project;
        project.withComponent(GitConfig.class, gitConfig -> {
            try {
                this.gitHelper = new GitHelper(project.getProjectDir());
            } catch (GitAPIException | IOException e) {
                safeToast("Git初始化失败,请删除项目目录下.git文件夹");
                //throw new RuntimeException("Class: " + getClass().getName(),e);
            }
            GitToolPage.this.gitConfig = gitConfig;
            // 初始化
            checkGitInit();
            // 账号
            initGitAccount();
            // 远程地址
            initGitOrigin();
            // 本地分支
            initLocalBranch();
            // 远程分支
            initRemoteBranch();
            // Git Help
            gitHelp();
            // commit
            initGitCommit();
            // push
            initGitPush();
            // pull
            initGitPull();
        });
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {

    }

    private void initOnClick(View view) {
        view.findViewById(R.id.code_menu_bottom_root).setOnClickListener(v -> {
            // do nothing
        });
        this.gitInitView = view.findViewById(R.id.git_init);
        this.gitAccountView = view.findViewById(R.id.git_account);
        this.gitOriginView = view.findViewById(R.id.git_origin_path);
        this.localBranchView = view.findViewById(R.id.git_local_branch);
        this.originBranchView = view.findViewById(R.id.git_origin_branch);
        this.gitHelpView = view.findViewById(R.id.git_help);
        this.gitCommitView = view.findViewById(R.id.git_commit);
        this.gitPushView = view.findViewById(R.id.git_push);
        this.gitPullView = view.findViewById(R.id.git_pull);
    }

    private void checkGitInit() {
        File gitDir = project.getChildFile(GitHelper.DOT_GIT);
        boolean initialized = gitDir.exists();
        if (initialized) {
            gitInitView.setDefaultText(getContext().getString(R.string.text_git_init_state_on));
        } else {
            gitInitView.setDefaultText(getContext().getString(R.string.text_git_init_state_off));
        }
        gitInitView.setClick(v -> {
            if (!initialized) {
                try {
                    gitHelper.init();
                } catch (GitAPIException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void initGitAccount() {
        this.credentialManager = Platform.getCredentialManager();
        this.credentialAttrs = credentialManager.createAttrs(GitConfig.class, GitConfig.KEY);
        this.credential = credentialManager.get(credentialAttrs);
        if (credential != null) {
            gitHelper.configUser(credential.username, credential.password);
            gitHelper.configCommitter(gitConfig.committerName, gitConfig.committerEmail);
            gitAccountView.setDefaultText(credential.username);
        }

        gitAccountView.setClick(v -> {
            BottomFormDialog dialog = BottomFormDialog.make(getContext());
            dialog.setTitle(R.string.dialog_title_account_config);
            dialog.setPositiveButton(R.string.dialog_button_ok, form -> {
                String name = form.getInput(InputKeys.GIT_USERNAME).getStringValue();
                String pass = form.getInput(InputKeys.GIT_PASSWORD).getStringValue();
                String committerName = form.getInput(InputKeys.GIT_COMMITTER_NAME).getStringValue();
                String committerEmail = form.getInput(InputKeys.GIT_COMMITTER_EMAIL).getStringValue();
                gitConfig.committerName = committerName;
                gitConfig.committerEmail = committerEmail;
                gitHelper.configUser(name, pass);
                gitHelper.configCommitter(committerName, committerEmail);
                gitAccountView.setDefaultText(name);

                Credential newCredential = new Credential(name, pass);
                credentialManager.set(credentialAttrs, newCredential);
                this.credential = newCredential;

                dialog.dismiss();
            });
            Form messages = new Form();
            String username = "";
            if (credential != null && credential.username != null) {
                username = credential.username;
            }
            String password = "";
            if (credential != null && credential.password != null) {
                password = credential.password;
            }
            messages.addInput(
                    new FormInput(
                            FormInput.Kind.STRING,
                            InputKeys.GIT_USERNAME,
                            getContext().getString(R.string.config_git_user),
                            getContext().getString(R.string.config_git_user_desc),
                            username
                    )
            );
            messages.addInput(
                    new PasswordFormInput(
                            FormInput.Kind.STRING,
                            InputKeys.GIT_PASSWORD,
                            getContext().getString(R.string.config_git_password),
                            getContext().getString(R.string.config_git_password_desc),
                            password
                    )
            );
            messages.addInput(
                    new FormInput(
                            FormInput.Kind.STRING,
                            InputKeys.GIT_COMMITTER_NAME,
                            getContext().getString(R.string.config_git_committer_name),
                            getContext().getString(R.string.config_git_committer_name_desc),
                            gitConfig.committerName == null ? "" : gitConfig.committerName
                    )
            );
            messages.addInput(
                    new FormInput(
                            FormInput.Kind.STRING,
                            InputKeys.GIT_COMMITTER_EMAIL,
                            getContext().getString(R.string.config_git_committer_email),
                            getContext().getString(R.string.config_git_committer_email_desc),
                            gitConfig.committerEmail == null ? "" : gitConfig.committerEmail
                    )
            );
            dialog.setForm(messages);
        });
    }

    private void initGitOrigin() {
        gitOriginView.setClick(v -> {
            String url = null;
            try {
                url = gitHelper.remoteUrlGetFirst();
            } catch (GitAPIException | URISyntaxException e) {
                e.printStackTrace();
            }
            QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(getContext());
            dialog.setTitle(R.string.dialog_title_origin);
            dialog.setText(url == null ? "" : url);
            dialog.setInputTitle(R.string.dialog_hint_origin);
            dialog.setPositiveButton(R.string.dialog_button_ok, view -> {
                String text = dialog.getText();
                try {
                    gitHelper.remoteSet(text);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                dialog.dismiss();
            });
        });
    }

    private void initLocalBranch() {
        if (gitConfig.localBranch != null) {
            localBranchView.setDefaultText(gitConfig.localBranch);
        }
        localBranchView.setClick(v -> {
            QiBottomTextInputDialog dialog = QiBottomTextInputDialog.Companion.make(getContext());
            dialog.setTitle(R.string.dialog_title_local_branch);
            dialog.setText(gitConfig.localBranch == null ? DEFAULT_BRANCH_NAME : gitConfig.localBranch);
            dialog.setInputTitle(R.string.dialog_hint_local_branch);
            dialog.setPositiveButton(R.string.dialog_button_ok, view -> {
                String text = dialog.getText();
                if (!text.equals(gitConfig.localBranch)) {
                    try {
                        gitHelper.checkout(text);
                        localBranchView.setDefaultText(text);
                        gitConfig.localBranch = text;
                    } catch (GitAPIException | IOException e) {
                        Toast.makeText(getActivity(), R.string.tip_local_branch_checkout_fail, Toast.LENGTH_SHORT).show();
                    }
                }
                dialog.dismiss();
            });
        });
    }

    private void initRemoteBranch() {
        if (gitConfig.remoteBranch != null) {
            originBranchView.setDefaultText(gitConfig.remoteBranch);
        }
        originBranchView.setClick(v -> {
            QiBottomTextInputDialog dialog = QiBottomTextInputDialog.Companion.make(getContext());
            dialog.setTitle(R.string.dialog_title_remote_branch);
            dialog.setText(gitConfig.remoteBranch == null ? DEFAULT_BRANCH_NAME : gitConfig.remoteBranch);
            dialog.setInputTitle(R.string.dialog_hint_remote_branch);
            dialog.setPositiveButton(R.string.dialog_button_ok, view -> {
                String text = dialog.getText();
                if (!text.equals(gitConfig.remoteBranch)) {
                    originBranchView.setDefaultText(text);
                    gitConfig.remoteBranch = text;
                }
                dialog.dismiss();
            });
        });
    }

    private void initGitCommit() {
        gitCommitView.setClick(v -> {
            if (!checkGitUserConfigured()) {
                return;
            }
            QiBottomTextInputDialog dialog = QiBottomTextInputDialog.Companion.make(getContext());
            dialog.setTitle(R.string.dialog_title_commit);
            dialog.setInputTitle(R.string.dialog_content_commit);
            dialog.setPositiveButton(R.string.dialog_button_ok, view -> {
                String text = dialog.getText();
                gitCommitAsync(text);
                dialog.dismiss();
            });
        });
    }

    private void gitCommitAsync(String msg) {
        QiLoadingDialog dialog = QiLoadingDialog.make(getContext());
        dialog.setTitle(R.string.dialog_title_committing);
        dialog.setTipText(R.string.dialog_content_committing);
        dialog.setCancelable(false);
        dialog.show();
        BackgroundTask.getInstance().execute(() -> {
            try {
                Logger logger = Platform.getLogger();
                DirCache dirCache = gitHelper.addAll();
                gitHelper.commit(msg);
                getActivity().runOnUiThread(() -> {
                    toast("提交本地变更成功，可以进行推送", Toast.LENGTH_SHORT);
                    int entryCount = dirCache.getEntryCount();
                    for (int i = 0; i < entryCount; i++) {
                        DirCacheEntry entry = dirCache.getEntry(i);
                        if (!entry.isUpdateNeeded()) {
                            continue;
                        }
                        logger.info("变更: " + entry.getPathString());
                    }
                    dialog.dismiss();
                });
            } catch (GitAPIException e) {
                safeToast(e.getMessage());
            }
        });
    }

    private void initGitPush() {
        gitPushView.setClick(v -> {
            if (!checkGitUserConfigured()) {
                return;
            }
            String remoteBranch = gitConfig.remoteBranch;
            if (remoteBranch == null) {
                remoteBranch = DEFAULT_BRANCH_NAME;
            }
            gitPushAsync(remoteBranch);
        });
    }

    private void gitPushAsync(String branchName) {
        QiLoadingDialog dialog = QiLoadingDialog.make(getContext());
        dialog.setTitle(R.string.dialog_title_pushing);
        dialog.setTipText(R.string.dialog_content_pushing);
        dialog.setCancelable(false);
        dialog.show();
        BackgroundTask.getInstance().execute(() -> {
            try {
                Iterable<PushResult> pushResults = gitHelper.push(branchName);
                for (PushResult pushResult : pushResults) {
                    Collection<RemoteRefUpdate> remoteUpdates = pushResult.getRemoteUpdates();
                    for (RemoteRefUpdate remoteUpdate : remoteUpdates) {
                        switch (remoteUpdate.getStatus()) {
                            case REJECTED_NONFASTFORWARD:
                                safeToast("推送失败，远程仓库内容版本已超过本地版本，请先拉取最新版同步后，再进行提交",
                                        Toast.LENGTH_SHORT);
                                break;
                            case REJECTED_NODELETE:
                                safeToast("推送失败，远程分支不允许删除文件");
                                break;
                            case REJECTED_REMOTE_CHANGED:
                                safeToast("推送失败，远程地址已变更");
                                break;
                            case REJECTED_OTHER_REASON:
                                safeToast("推送失败: " + remoteUpdate.getMessage());
                                break;
                            case UP_TO_DATE:
                                safeToast("没有任何变更可以推送");
                                break;
                            case NON_EXISTING:
                                safeToast("推送失败，远程地址已不存在");
                                break;
                            case OK:
                                safeToast("推送成功");
                                break;
                        }
                    }
                }
            } catch (Exception e) {
                safeToast(e.getMessage());
            }
            getActivity().runOnUiThread(() -> {
                dialog.dismiss();
            });
        });
    }

    private void initGitPull() {
        gitPullView.setClick(v -> {
            if (!checkGitUserConfigured()) {
                return;
            }
            String remoteBranch = gitConfig.remoteBranch;
            if (remoteBranch == null) {
                remoteBranch = DEFAULT_BRANCH_NAME;
            }
            gitPullAsync(remoteBranch);
        });
    }

    private void gitPullAsync(String branchName) {
        QiLoadingDialog dialog = QiLoadingDialog.make(getContext());
        dialog.setTitle(R.string.dialog_title_pulling);
        dialog.setTipText(R.string.dialog_content_pulling);
        dialog.setCancelable(false);
        dialog.show();
        BackgroundTask.getInstance().execute(() -> {
            try {
                PullResult pullResult = gitHelper.pull(branchName);
                if (pullResult.isSuccessful()) {
                    MergeResult mergeResult = pullResult.getMergeResult();
                    switch (mergeResult.getMergeStatus()) {
                        case FAST_FORWARD:
                        case FAST_FORWARD_SQUASHED:
                            safeToast("已变更为最新内容");
                            break;
                        case ALREADY_UP_TO_DATE:
                            safeToast("当前本地内容已是最新，没有可同步内容");
                            break;
                        case MERGED:
                        case MERGED_SQUASHED:
                        case MERGED_NOT_COMMITTED:
                        case MERGED_SQUASHED_NOT_COMMITTED:
                            safeToast("最新变更已同步到本地");
                            break;
                        case FAILED:
                        case ABORTED:
                        case NOT_SUPPORTED:
                            safeToast("拉取失败");
                            break;
                        case CONFLICTING:
                        case CHECKOUT_CONFLICT:
                            Map<String, int[][]> conflicts = mergeResult.getConflicts();
                            if (conflicts != null) {
                                Logger logger = Platform.getLogger();
                                for (Map.Entry<String, int[][]> entry : conflicts.entrySet()) {
                                    int[][] c = entry.getValue();
                                    logger.error("Conflicts in file " + entry.getKey());
                                    for (int i = 0; i < c.length; ++i) {
                                        logger.error("  Conflict #" + i);
                                        for (int j = 0; j < (c[i].length) - 1; ++j) {
                                            if (c[i][j] >= 0) {
                                                logger.error("    Chunk for "
                                                        + mergeResult.getMergedCommits()[j] + " starts on line #"
                                                        + c[i][j]);
                                            }
                                        }
                                    }
                                }
                            }
                            break;
                    }
                } else {
                    safeToast("拉取失败");
                }
            } catch (Exception e) {
                safeToast(e.getMessage(), Toast.LENGTH_LONG);
            }
            getActivity().runOnUiThread(() -> {
                dialog.dismiss();
            });
        });
    }

    private void gitHelp() {
        gitHelpView.setClick(v -> {
            openBrowser(GIT_HELP_URL);
        });
    }

    private boolean checkGitUserConfigured() {
        if (credential == null || credential.username == null || credential.password == null) {
            safeToast("未配置Git账号信息");
            return false;
        }
        return true;
    }

    private void safeToast(String msg) {
        safeToast(msg, Toast.LENGTH_SHORT);
    }

    private void safeToast(String msg, int duration) {
        BackgroundTask.getInstance().post(() -> {
            toast(msg, duration);
        });
    }

    private void toast(String msg, int duration) {
        Toast.makeText(getActivity(), msg, duration).show();
    }
}
