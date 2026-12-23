package studio.git.lib;

import org.eclipse.jgit.api.AddCommand;
import org.eclipse.jgit.api.CheckoutCommand;
import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.CommitCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.ListBranchCommand;
import org.eclipse.jgit.api.PullCommand;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.PushCommand;
import org.eclipse.jgit.api.RmCommand;
import org.eclipse.jgit.api.Status;
import org.eclipse.jgit.api.TransportCommand;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.dircache.DirCache;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.ProgressMonitor;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.merge.MergeStrategy;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.RemoteConfig;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.util.FileUtils;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Set;

/**
 * Git功能辅助类
 *
 * @author Scave
 */
public final class GitHelper {
    public static final String DOT_GIT = Constants.DOT_GIT;
    public static final String BRANCH_MAIN = "main";
    public static final String BRANCH_MASTER = "master";
    public static final String BRANCH_TEMP = "temp";
    public static final String SEPARATOR = "/";
    public final static String REMOTE_NAME_ORIGIN = "origin";

    private final File projectDir;
    private String username;
    private String password;
    private String committerName;
    private String committerEmail;
    //当前所操作git对象
    private Git git;

    public GitHelper(File projectDir) throws GitAPIException, IOException {
        this.projectDir = projectDir;
        init();
        open();
    }

    /**
     * 配置用户名和密码
     */
    public void configUser(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * 配置提交者名称和邮箱
     */
    public void configCommitter(String committerName, String committerEmail) {
        this.committerName = committerName;
        this.committerEmail = committerEmail;
    }

    public String getCommitterName() {
        if (committerName == null || committerName.isEmpty()) {
            return username;
        }
        return committerName;
    }

    public String getCommitterEmail() {
        if (committerEmail == null || committerEmail.isEmpty()) {
            return username;
        }
        return committerEmail;
    }

    /**
     * 初始化
     */
    public void init() throws GitAPIException {
        if (new File(projectDir, Constants.DOT_GIT).isDirectory()) {
            return;
        }
        Git.init().setDirectory(projectDir).call();
    }

    /**
     * 重新设置remote
     *
     * @param url URL
     */
    public void remoteSet(String url) throws URISyntaxException, IOException {
        String firstRemoteName = remoteGetFirst(); //保证 first url与 first remoteName对应
        if (firstRemoteName == null) {
            return;
        }
        // 更新本地配置
        StoredConfig storedConfig = git.getRepository().getConfig();
        storedConfig.setString("remote", firstRemoteName, "url", url);
        storedConfig.save();
        // 更新远程配置
        RemoteConfig remoteConfig = new RemoteConfig(storedConfig, firstRemoteName);
        remoteConfig.addFetchRefSpec(new RefSpec());
        remoteConfig.update(storedConfig);
    }

    public String remoteGetFirst() throws URISyntaxException {
        List<RemoteConfig> remoteConfigs = RemoteConfig.getAllRemoteConfigs(git.getRepository().getConfig());
        if (remoteConfigs.isEmpty()) {
            return REMOTE_NAME_ORIGIN;
        }
        return remoteConfigs.get(0).getName();
    }

    public String remoteUrlGetFirst() throws GitAPIException, URISyntaxException {
        String firstRemoteName = remoteGetFirst(); //保证 first url与 first remoteName对应
        if (firstRemoteName == null) {
            return null;
        }
        return git.getRepository().getConfig().getString("remote", firstRemoteName, "url");
    }

    /**
     * 打开当前工程Git
     */
    public void open() throws IOException {
        if (projectDir.exists()) {
            this.git = Git.open(projectDir);
        }
        if (git == null) {
            throw new IOException("打开Git失败");
        }
        StoredConfig storedConfig = git.getRepository().getConfig();
        try {
            RemoteConfig remoteConfig = new RemoteConfig(storedConfig, remoteGetFirst());
            remoteConfig.addFetchRefSpec(new RefSpec());
            remoteConfig.update(storedConfig);
            storedConfig.save();
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
    }

    /**
     * 拉取指定远程分支
     *
     * @param branchName 分支名称
     */
    public PullResult pull(String branchName) throws GitAPIException, URISyntaxException {
        return pull(findRemoteRef(branchName));
    }

    /**
     * 拉取指定远程分支
     *
     * @param ref 分支引用
     */
    public PullResult pull(Ref ref) throws GitAPIException, URISyntaxException {
        PullCommand pull = git.pull();
        configTransportSSH(pull, username, password);
        pull.setRemote(remoteGetFirst());
        pull.setStrategy(MergeStrategy.RECURSIVE);
        if (ref != null) {
            String branchName = getBranchName(ref);
            pull.setRemoteBranchName(branchName);
        } else {
            pull.setRemoteBranchName(BRANCH_MAIN);
        }
        return pull.call();
    }

    /**
     * 推送到指定远程分支
     *
     * @param branchName 分支名称
     */
    public Iterable<PushResult> push(String branchName) throws GitAPIException, URISyntaxException {
        return push(branchName, false);
    }

    /**
     * 推送到指定远程分支
     *
     * @param branchName 分支名称
     * @param monitor    进度监听器
     */
    public Iterable<PushResult> push(String branchName, ProgressMonitor monitor) throws GitAPIException, URISyntaxException {
        return push(branchName, false, monitor);
    }

    /**
     * 推送到指定远程分支
     *
     * @param branchName 分支名称
     * @param force      是否强制推送
     */
    public Iterable<PushResult> push(String branchName, boolean force) throws GitAPIException, URISyntaxException {
        return push(findRemoteRef(branchName), force, null);
    }

    /**
     * 推送到指定远程分支
     *
     * @param branchName 分支名称
     * @param force      是否强制推送
     * @param monitor    进度监听器
     */
    public Iterable<PushResult> push(String branchName, boolean force, ProgressMonitor monitor) throws GitAPIException, URISyntaxException {
        return push(findRemoteRef(branchName), force, monitor);
    }

    /**
     * 推送
     *
     * @param ref 分支引用对象
     */
    public Iterable<PushResult> push(Ref ref) throws GitAPIException, URISyntaxException {
        return push(ref, false, null);
    }

    /**
     * 推送
     *
     * @param ref     分支引用对象
     * @param monitor 进度监听器
     */
    public Iterable<PushResult> push(Ref ref, ProgressMonitor monitor) throws GitAPIException, URISyntaxException {
        return push(ref, false, monitor);
    }

    /**
     * 推送
     *
     * @param ref   分支引用对象
     * @param force 是否强制推送
     */
    public Iterable<PushResult> push(Ref ref, boolean force, ProgressMonitor monitor) throws GitAPIException, URISyntaxException {
        PushCommand push = git.push();
        configTransportSSH(push, username, password);
        push.setRemote(remoteGetFirst());
        if (ref != null) {
            push.add(ref);
        }
        if (monitor != null) {
            push.setProgressMonitor(monitor);
        }
        push.setForce(force);
        return push.call();
    }

    /**
     * git add 命令
     *
     * @param modifiedFiles 欲add的文件
     */
    public DirCache add(List<String> modifiedFiles) throws GitAPIException {
        AddCommand add = git.add();
        Status status = git.status().call();
        Set<String> modified = status.getModified();
        for (String modifiedFile : modified) {
            if (!modifiedFiles.contains(modifiedFile.substring(modifiedFile.lastIndexOf(SEPARATOR)))) {
                //TODO Log.w("Git", "添加了不必要的文件:" + modifiedFile);
            }
            add.addFilepattern(modifiedFile);
        }
        return add.call();
    }

    /**
     * git add . 命令
     *
     * 添加新增的文件，并移除被删除的文件
     */
    public DirCache addAll() throws GitAPIException {
        Status status = git.status().call();

        // 1. 添加所有修改/新增文件
        AddCommand add = git.add();
        add.addFilepattern(".");
        DirCache dirCache = add.call();

        // 2. 移除已删除的文件（missing）
        Set<String> missing = status.getMissing();
        if (!missing.isEmpty()) {
            RmCommand rm = git.rm();
            for (String file : missing) {
                rm.addFilepattern(file);
            }
            rm.call();
        }

        return dirCache;
    }

    /**
     * git commit 提交
     *
     * @param message 提交信息
     */
    public RevCommit commit(String message) throws GitAPIException {
        CommitCommand commit = git.commit();
        commit.setMessage(message);
        commit.setAuthor(getCommitterName(), getCommitterEmail());
        commit.setCommitter(getCommitterName(), getCommitterEmail());
        return commit.call();
    }

    /**
     * 切换到指定分支
     *
     * @param branchName 分支名称
     */
    public Ref checkout(String branchName) throws GitAPIException, IOException {
        CheckoutCommand checkoutCommand = git.checkout();
        checkoutCommand.setName(branchName);
        if (!refExist(branchName)) {
            checkoutCommand.setCreateBranch(true);
        }
        return checkoutCommand.call();
    }

    /**
     * 1. checkout至pre或master分支
     * 2. git pull拉取最新代码
     * 3. 从本地pre或master分支checkout至临时分支
     *
     * @param ref : 当前分支引用
     * @return org.eclipse.jgit.lib.Ref : checkout分支后的分支引用
     */
    public Ref checkout2Temp(Ref ref) throws GitAPIException, IOException, URISyntaxException {
        // 1. 将远程分支check至本地，分支名称与远程同名，如果本地分支不存在则创建
        CheckoutCommand checkout = git.checkout();
        // 设置远程分支
        checkout.setStartPoint(ref.getName());
        // 设置本地分支名称
        checkout.setName(getBranchName(ref));
        // 如果本地不存在同名分支则创建
        if (!refExist(getBranchName(ref))) {
            checkout.setCreateBranch(true);
        }
        Ref preOrMasterRef = checkout.call();
        if (preOrMasterRef == null) {
            return null;
        }
        // pull最新代码
        PullResult pullResult = pull(preOrMasterRef);
        if (!pullResult.isSuccessful()) {
            return null;
        }
        // 如果本地存在临时分支则删除
        if (refExist(BRANCH_TEMP)) {
            git.branchDelete().setBranchNames(BRANCH_TEMP).setForce(true).call();
        }
        // 如果远程存在临时分支则删除
        Ref remoteTemp = findRemoteRef(BRANCH_TEMP);
        if (remoteTemp != null) {
            RefSpec refSpec = new RefSpec().setSource(null).setDestination(getDestination(BRANCH_TEMP));
            git.push().setRefSpecs(refSpec).setRemote(Constants.DEFAULT_REMOTE_NAME).call();
        }
        // 创建本地临时分支
        checkout = git.checkout();
        checkout.setStartPoint(ref.getName());
        checkout.setName(BRANCH_TEMP);
        checkout.setCreateBranch(true);
        return checkout.call();
    }

    /**
     * 查找远程分支
     *
     * @param branchName : 分支名称
     * @return org.eclipse.jgit.lib.Ref : 返回远程分支引用
     */
    public Ref findRemoteRef(String branchName) throws GitAPIException {
        Ref existRef = null;
        if (git != null) {
            ListBranchCommand listBranchCommand = git.branchList();
            listBranchCommand.setListMode(ListBranchCommand.ListMode.ALL);
            List<Ref> refs = listBranchCommand.call();
            for (Ref ref : refs) {
                if (getBranchName(ref).equals(branchName)) {
                    existRef = ref;
                    break;
                }
            }
        }
        return existRef;
    }

    /**
     * 判断本地分支是否存在
     *
     * @param branchName : 分支名称
     * @return boolean : 是否存在
     */
    public boolean refExist(String branchName) throws IOException {
        return git.getRepository().resolve(branchName) != null;
    }

    public Ref getRemoteMain() throws GitAPIException {
        Ref ref = findRemoteRef(BRANCH_MAIN);
        return ref;
    }

    public Ref getRemoteMaster() throws GitAPIException {
        Ref ref = findRemoteRef(BRANCH_MASTER);
        return ref;
    }

    public String getBranchName(Ref ref) {
        return ref.getName().substring(ref.getName().lastIndexOf(SEPARATOR) + 1);
    }

    public String getDestination(String branchName) {
        return Constants.R_HEADS + branchName;
    }

    /**
     * 配置SSH会话
     *
     * @param transportCommand 欲配置请求命令
     * @param username         用户名
     * @param password         密码
     */
    public static void configTransportSSH(TransportCommand<?, ?> transportCommand, String username, String password) {
        CredentialsProvider credentialsProvider = new UsernamePasswordCredentialsProvider(username, password);
        transportCommand.setCredentialsProvider(credentialsProvider);
    }

    /**
     * 克隆main分支
     *
     * @param url        git地址
     * @param projectDir 欲克隆到路径
     */
    public static Git clone(String url, String projectDir) throws GitAPIException, IOException {
        return clone(url, projectDir, null, null, null, null);
    }

    /**
     * 克隆main分支
     *
     * @param url        git地址
     * @param projectDir 欲克隆到路径
     * @param monitor    进度回调
     */
    public static Git clone(String url, String projectDir, ProgressMonitor monitor) throws GitAPIException, IOException {
        return clone(url, projectDir, null, null, null, monitor);
    }

    /**
     * 克隆main分支
     *
     * @param url        git地址
     * @param projectDir 欲克隆到路径
     * @param username   用户名
     * @param password   密码
     * @param monitor    进度回调
     */
    public static Git clone(String url, String projectDir, String username, String password, ProgressMonitor monitor) throws GitAPIException, IOException {
        return clone(url, projectDir, username, password, null, monitor);
    }

    /**
     * 克隆指定分支，如果本地目录存在则先删除后再clone
     *
     * @param uri        Git地址
     * @param projectDir 欲克隆到目录
     * @param branchName 分支名称
     */
    public static Git clone(String uri, String projectDir, String branchName) throws GitAPIException, IOException {
        return clone(uri, projectDir, null, null, branchName, null);
    }

    /**
     * 克隆指定分支，如果本地目录存在则先删除后再clone
     *
     * @param uri        Git地址
     * @param projectDir 欲克隆到目录
     * @param username   用户名
     * @param password   密码
     * @param branchName 分支名称
     * @param monitor    进度回调
     */
    public static Git clone(String uri, String projectDir, String username, String password, String branchName, ProgressMonitor monitor) throws GitAPIException, IOException {
        CloneCommand cloneCommand = Git.cloneRepository();
        File file = new File(projectDir);
        if (file.exists()) {
            FileUtils.delete(file);
        }
        cloneCommand.setURI(uri);
        cloneCommand.setDirectory(file);
        if (username != null && password != null) {
            configTransportSSH(cloneCommand, username, password);
        }
        if (branchName != null) {
            cloneCommand.setBranch(branchName);
        }
        if (monitor != null) {
            cloneCommand.setProgressMonitor(monitor);
        }
        return cloneCommand.call();
    }
}
