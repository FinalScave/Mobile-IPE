package studio.git.model;

import com.rapid.api.project.Project;
import com.rapid.api.project.component.BaseComponent;
import com.rapid.api.project.component.Component;
import com.rapid.api.project.component.PersistenceConfig;
import com.rapid.api.project.component.StatePersistent;

public class GitConfig extends BaseComponent implements StatePersistent<GitConfig> {
    public final static String KEY = "Git-VCS";

    public String committerName;
    public String committerEmail;
    public String localBranch;
    public String remoteBranch;

    @Override
    public void dispose() {

    }

    @Override
    public GitConfig getState() {
        return this;
    }

    @Override
    public void loadState(GitConfig state) {
        this.committerName = state.committerName;
        this.committerEmail = state.committerEmail;
        this.localBranch = state.localBranch;
        this.remoteBranch = state.remoteBranch;
    }

    @Override
    public PersistenceConfig getPersistenceConfig() {
        return new PersistenceConfig(Project.FILE_PERSISTENCE_STORAGE);
    }
}
