package com.rapid.program.impl.util;

import com.rapid.framework.program.model.ProgramModel;
import com.rapid.util.collection.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * 微程序加载顺序拓扑排序工具类
 * @author Scave
 */
public class ProgramTopographer {
    final Map<ProgramModel, Integer> inDegreeMap = new HashMap<>();
    final Map<ProgramModel, List<ProgramModel>> subModelMap = new HashMap<>();

    public List<ProgramModel> topology(List<ProgramModel> models) {
        for (ProgramModel model : models) {
            if (model.getParent() == null && model.getRequires() == null) {
                addNode(model);
            } else if (model.getParent() != null) {
                ProgramModel parentModel = findModel(models, model.getParent());
                if (parentModel != null) {
                    addEdge(parentModel, model);
                }
            } else {
                for (String require : model.getRequires()) {
                    ProgramModel dependsModel = findModel(models, require);
                    if (dependsModel != null) {
                        addEdge(dependsModel, model);
                    }
                }
            }
        }
        return topologicalSort();
    }

    ProgramModel findModel(List<ProgramModel> models, String id) {
        for (ProgramModel model : models) {
            if (model.getId().equals(id)) {
                return model;
            }
        }
        return null;
    }

    void addNode(ProgramModel model) {
        inDegreeMap.put(model, 0);
    }

    void addEdge(ProgramModel parent, ProgramModel subModel) {
        List<ProgramModel> subModels = subModelMap.get(parent);
        if (subModels == null) {
            subModels = new ArrayList<>();
            subModelMap.put(parent, subModels);
        }
        subModels.add(subModel);
        Integer degree = inDegreeMap.get(subModel);
        if (degree == null) {
            degree = 0;
        }
        inDegreeMap.put(subModel, degree + 1);
    }

    int deInDegree(ProgramModel model) {
        if (inDegreeMap.containsKey(model)) {
            int newDegree = inDegreeMap.get(model) - 1;
            inDegreeMap.put(model, newDegree);
            return newDegree;
        }
        return 0;
    }

    List<ProgramModel> topologicalSort() {
        List<ProgramModel> sortModels = new ArrayList<>();
        final Queue<ProgramModel> queue = new LinkedList<>();
        Set<Map.Entry<ProgramModel, Integer>> degrees = inDegreeMap.entrySet();
        for (Map.Entry<ProgramModel, Integer> degree : degrees) {
            if (degree.getValue() == 0) {
                queue.add(degree.getKey());
            }
        }
        while (!queue.isEmpty()) {
            ProgramModel model = queue.poll();
            if (model != null) {
                sortModels.add(model);
            }
            List<ProgramModel> subModels = this.subModelMap.get(model);
            if (subModels != null) {
                for (ProgramModel subModel : subModels) {
                    if (deInDegree(subModel) == 0) {
                        queue.add(subModel);
                    }
                }
            }
        }
        recycle();
        return sortModels;
    }

    void recycle() {
        inDegreeMap.clear();
        subModelMap.clear();
    }
}
