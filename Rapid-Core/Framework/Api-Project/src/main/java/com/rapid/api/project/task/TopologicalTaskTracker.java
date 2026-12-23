package com.rapid.api.project.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

class TopologicalTaskTracker {

    private final Queue<TaskDescriptor> freeTaskQueue = new ConcurrentLinkedQueue<>();
    private final Map<Task, TaskDescriptor> descriptorMap = new HashMap<>();
    private final AtomicInteger finishedTaskCount = new AtomicInteger();

    public TopologicalTaskTracker(Task finalTask) {
        collectTasks(finalTask);
        linkNodes();
        collectInitialTasks();
    }

    private void collectTasks(Task task) {
        if (task == null || descriptorMap.containsKey(task)) {
            return;
        }
        TaskDependency dependency = task.getDependency();
        List<Task> dependencyList = null;
        if (dependency != null) {
            dependencyList = dependency.getDependencyTasks();
        }
        int dependencyCount = dependencyList != null ? dependencyList.size() : 0;
        descriptorMap.put(task, new TaskDescriptor(task, dependencyCount));
        if (dependencyList != null) {
            for (Task dependencyTask : dependencyList) {
                collectTasks(dependencyTask);
            }
        }
    }

    private void linkNodes() {
        for (Task task : descriptorMap.keySet()) {
            // Edge: Task <- DependencyTask
            TaskDependency dependency = task.getDependency();
            if (dependency == null) {
                continue;
            }
            List<Task> dependencyTasks = dependency.getDependencyTasks();
            if (dependencyTasks == null) {
                continue;
            }
            TaskDescriptor selfDescriptor = descriptorMap.get(task);
            for (Task dependencyTask : dependencyTasks) {
                // TaskDescriptor is always non-null here
                descriptorMap.get(dependencyTask).addNextTask(selfDescriptor);
            }
        }
    }

    private void collectInitialTasks() {
        for (TaskDescriptor descriptor : descriptorMap.values()) {
            if (descriptor.waitingCount.get() == 0) {
                freeTaskQueue.add(descriptor);
            }
        }
    }

    public Task pollOneTask() {
        TaskDescriptor descriptor = freeTaskQueue.poll();
        return descriptor != null ? descriptor.task : null;
    }

    public void onTaskFinished(Task task) {
        if (task == null) {
            return;
        }
        TaskDescriptor descriptor = descriptorMap.get(task);
        if (descriptor == null) {
            return;
        }
        finishedTaskCount.getAndIncrement();
        descriptor.releaseNextTasks();
    }

    public int getTotalTaskCount() {
        return descriptorMap.size();
    }

    public int getFinishedTaskCount() {
        return finishedTaskCount.get();
    }

    private class TaskDescriptor {

        private final Task task;
        private final AtomicInteger waitingCount;
        private List<TaskDescriptor> nextTasks;

        TaskDescriptor(Task task, int dependencyCount) {
            this.task = task;
            waitingCount = new AtomicInteger(dependencyCount);
        }

        void addNextTask(TaskDescriptor nextTask) {
            if (nextTasks == null) {
                nextTasks = new ArrayList<>();
            }
            nextTasks.add(nextTask);
        }

        void releaseNextTasks() {
            if (nextTasks == null) {
                return;
            }
            for (TaskDescriptor nextTask : nextTasks) {
                int rest = nextTask.waitingCount.decrementAndGet();
                if (rest == 0) {
                    freeTaskQueue.add(nextTask);
                }
            }
        }

    }

}
