package com.rapid.api.project.builder;

import java.util.ArrayList;
import java.util.List;

/**
 * Target节点，是链式结构，每一个节点中存在多个可以并行的Target
 */
public class TargetNode {
    private TargetNode next;
    private List<Target> targets;

    private TargetNode() { }

    public void addTarget(Target target) {
        if (targets == null) {
            targets = new ArrayList<>();
        }
        targets.add(target);
    }

    public boolean hasAnyTarget() {
        return targets != null;
    }

    public List<Target> getTargets() {
        return targets;
    }
}
