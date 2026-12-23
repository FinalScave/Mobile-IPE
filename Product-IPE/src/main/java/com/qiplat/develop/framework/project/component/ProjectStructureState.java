package com.qiplat.develop.framework.project.component;

import com.rapid.api.component.widget.tree.StructureStates;
import com.rapid.api.project.Project;
import com.rapid.api.project.component.BaseComponent;
import com.rapid.api.project.component.Component;
import com.rapid.api.project.component.PersistenceConfig;
import com.rapid.api.project.component.StatePersistent;

import java.util.List;

public class ProjectStructureState extends BaseComponent implements StatePersistent<ProjectStructureState> {
    public List<String> expandPaths;
    public int scrollPos;
    public int scrollTop;

    public ProjectStructureState() {
    }

    public void copyFromViewState(StructureStates states) {
        this.expandPaths = states.expandPaths;
        this.scrollPos = states.scrollPos;
        this.scrollTop = states.scrollTop;
    }

    @Override
    public void dispose() {
        if (expandPaths != null) {
            expandPaths.clear();
            expandPaths = null;
        }
    }

    @Override
    public ProjectStructureState getState() {
        return this;
    }

    @Override
    public void loadState(ProjectStructureState state) {
        this.expandPaths = state.expandPaths;
        this.scrollPos = state.scrollPos;
        this.scrollTop = state.scrollTop;
    }

    @Override
    public PersistenceConfig getPersistenceConfig() {
        return new PersistenceConfig(Project.FILE_PERSISTENCE_STORAGE);
    }

    @Override
    public String toString() {
        return "ProjectStructureState{" +
                "expandPaths=" + expandPaths +
                ", scrollPos=" + scrollPos +
                ", scrollTop=" + scrollTop +
                '}';
    }
}
