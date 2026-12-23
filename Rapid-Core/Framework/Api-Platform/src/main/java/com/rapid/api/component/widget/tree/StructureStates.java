package com.rapid.api.component.widget.tree;

import java.util.List;

/**
 * 工程结构状态
 */
public class StructureStates {
    public List<String> expandPaths;
    public int scrollPos;
    public int scrollTop;

    public StructureStates() {
    }

    public StructureStates(List<String> expandPaths) {
        this.expandPaths = expandPaths;
    }

    public StructureStates(List<String> expandPaths, int scrollPos, int scrollTop) {
        this.expandPaths = expandPaths;
        this.scrollPos = scrollPos;
        this.scrollTop = scrollTop;
    }
}
