package com.rapid.api.project.component.running;

import com.rapid.api.project.Project;
import com.rapid.api.project.component.Component;
import com.rapid.api.project.component.PersistenceConfig;
import com.rapid.api.project.component.StatePersistent;
import com.rapid.framework.data.observer.DefaultSingleObservable;
import com.rapid.framework.data.observer.SingleObservable;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.text.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class RunManager extends DefaultSingleObservable<RunConfiguration>
        implements Component, StatePersistent<RunManager.UserConfigData> {
    private List<RunConfiguration> runConfigurations = new ArrayList<>();
    private RunConfiguration activeRunConfiguration;

    public List<RunConfiguration> getRunConfigurations() {
        return this.runConfigurations;
    }

    public void addRunConfiguration(RunConfiguration newConfig) {
        if (CollectionUtils.hasAny(runConfigurations, config -> config.getId().equals(newConfig.getId()))) {
            return;
        }
        runConfigurations.add(newConfig);
    }

    public void removeRunConfiguration(String id) {
        CollectionUtils.removeFirst(runConfigurations, config -> config.getId().equals(id));
    }

    public RunConfiguration getRunConfiguration(String id) {
        return CollectionUtils.findFirst(runConfigurations,
                configuration -> configuration.getId().equals(id));
    }

    public RunConfiguration getActiveRunConfiguration() {
        return activeRunConfiguration;
    }

    public void setActiveRunConfiguration(RunConfiguration activeRunConfiguration) {
        this.activeRunConfiguration = activeRunConfiguration;
        notifyObserver(activeRunConfiguration);
    }

    @Override
    public UserConfigData getState() {
        return new UserConfigData(activeRunConfiguration == null ? null : activeRunConfiguration.getId());
    }

    @Override
    public void loadState(UserConfigData state) {
        for (RunConfiguration runConfiguration : runConfigurations) {
            if (StringUtils.isEqualIgnoreCase(runConfiguration.getId(), state.id)) {
                setActiveRunConfiguration(runConfiguration);
                return;
            }
        }
        setActiveRunConfiguration(null);
    }

    @Override
    public PersistenceConfig getPersistenceConfig() {
        return new PersistenceConfig(Project.FILE_PERSISTENCE_STORAGE);
    }

    @Override
    public void dispose() {
        super.dispose();
        runConfigurations.clear();
        runConfigurations = null;
        activeRunConfiguration = null;
    }

    @Override
    public void didOpenProject(Project project) {

    }

    @Override
    public void didCloseProject(Project project) {

    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override
    public String toString() {
        return "RunManager{" +
                "activeRunConfiguration=" + activeRunConfiguration.getId() +
                '}';
    }

    public static class UserConfigData {
        public String id;

        public UserConfigData() {
        }

        public UserConfigData(String id) {
            this.id = id;
        }
    }
}
