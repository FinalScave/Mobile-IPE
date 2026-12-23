package com.rapid.api.project.task;

import static com.rapid.util.android.LocaleUtils.isChinese;

import android.annotation.SuppressLint;
import android.util.ArraySet;

import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 基础Task执行器第二版
 */
public class DefaultTaskExecutor implements TaskExecutor {
    private final static String TASK = isChinese() ? "任务" : "Task";
    private final static String NO_SOURCE = isChinese() ? "跳过" : "NO-SOURCE";
    private final static String UP_TO_DATE = isChinese() ? "无需执行" : "UP-TO-DATE";
    private final static String EXECUTION_INTERRUPT = isChinese() ? "执行中断" : "EXECUTION INTERRUPTED";
    private final static String EXECUTION_FAIL = isChinese() ? "执行失败" : "EXECUTION FAILED";
    private final static String RESULT_TIME = isChinese()
            ? "构建完毕，累计耗时"
            : "EXECUTE SUCCESSFUL in ";
    private final static String CIRCULAR_DEPENDENCY = isChinese()
            ? "任务存在循环依赖"
            : "CIRCULAR TASK DEPENDENCY";
    private final static String HOUR = isChinese() ? "小时" : "h";
    private final static String MINUTE = isChinese() ? "分" : "m";
    private final static String SECOND = isChinese() ? "秒" : "s";
    private final static String MS = isChinese() ? "毫秒" : "ms";

    private OnExecuteListener listener;
    private Project project;
    private ProjectVariant variant;
    private Logger logger;
    private Task currentTask;
    private long startTime;
    private int maxThreadCount;
    private ExecutorService mainExecutor;
    private TaskSyncThreadPool syncThreadPool;
    private volatile boolean interrupted;
    private volatile boolean executing;

    public DefaultTaskExecutor(Project project, Logger logger) {
        this(project, logger, 4);
    }

    public DefaultTaskExecutor(Project project, Logger logger, int maxThreadCount) {
        this.project = project;
        this.logger = logger;
        this.maxThreadCount = maxThreadCount;
    }

    @Override
    public void setProjectVariant(ProjectVariant variant) {
        this.variant = variant;
    }

    @Override
    public void execute(Task task) {
        execute(task, null);
    }

    @Override
    public void execute(Task task, OnResultListener listener) {
        if (mainExecutor == null) {
            mainExecutor = Executors.newFixedThreadPool(1);
            maxThreadCount -= 1;
        }
        mainExecutor.execute(() -> {
            waitCancel();
            this.startTime = System.currentTimeMillis();
            this.executing = true;
            this.interrupted = false;
            ExecutorResult result;
            try {
                executeInternal(task);
                result = ExecutorResult.SUCCESS;
            } catch (TaskInterruptError e) {
                result = ExecutorResult.INTERRUPT;
            } catch (Throwable e) {
                logger.trace(e);
                result = ExecutorResult.FAIL;
            }
            if (listener != null) {
                listener.onResult(result, getTime());
            }
            this.executing = false;
        });
    }

    @Override
    public ExecutorResult executeSync(Task task) {
        ExecutorResult result;
        try {
            executeInternal(task);
            result = ExecutorResult.SUCCESS;
        } catch (TaskInterruptError e) {
            result = ExecutorResult.INTERRUPT;
            logger.warning(TASK + ": " + project.getName()
                    + " ==> " + currentTask.getName() + " " + EXECUTION_INTERRUPT);
        } catch (Throwable e) {
            e.printStackTrace();
            logger.error(TASK + ": " + project.getName()
                    + " ==> " + currentTask.getName() + " " + EXECUTION_FAIL);
            logger.trace(e);
            result = ExecutorResult.FAIL;
        }
        return result;
    }

    @Override
    public boolean isExecuting() {
        return executing;
    }

    @Override
    public void interrupt() {
        this.interrupted = true;
        if (currentTask != null) {
            currentTask.interrupt();
        }
    }

    @Override
    public long getTime() {
        return System.currentTimeMillis() - startTime;
    }

    @SuppressLint("SimpleDateFormat")
    @Override
    public String getTimeResult() {
        long time = getTime();
        if (time > 1000 * 60 * 60) {
            return RESULT_TIME +
                    new SimpleDateFormat("HH" + HOUR + "mm" + MINUTE + "ss" + SECOND).format(time);
        } else if (time > 1000 * 60) {
            return RESULT_TIME +
                    new SimpleDateFormat("mm" + MINUTE + "ss" + SECOND).format(time);
        } else if (time > 10000) {
            return RESULT_TIME +
                    new SimpleDateFormat("ss" + SECOND).format(time);
        } else if (time > 1000) {
            return RESULT_TIME +
                    new SimpleDateFormat("s" + SECOND).format(time);
        } else {
            return RESULT_TIME + time + MS;
        }
    }

    @Override
    public void setOnExecuteListener(OnExecuteListener listener) {
        this.listener = listener;
    }

    @Override
    public TaskSyncThreadPool getSyncThreadPool() {
        if (syncThreadPool == null) {
            syncThreadPool = new TaskSyncThreadPool(maxThreadCount);
        }
        return syncThreadPool;
    }

    private void executeInternal(Task task) throws TaskInterruptError {
        if (task == null) {
            return;
        }
        if (listener != null) {
            listener.onStart(task);
        }
        TaskTopographer topographer = new TaskTopographer();
        List<Task> sortTasks = topographer.topology(task);
        for (Task orderedTask : sortTasks) {
            executeSingleTask(orderedTask);
        }
        if (listener != null) {
            listener.onFinish(task);
        }
    }

    private void executeSingleTask(Task task) throws TaskInterruptError {
        this.currentTask = task;
        task.prepare(project, variant, logger);
        String tip = TASK + ": " + project.getName() + " ==> " + task.getName();
        TaskState state = task.getState();
        if (state == TaskState.NO_SOURCE) {
            logger.info(tip + "(" + NO_SOURCE + ")");
        } else if (state == TaskState.UP_TO_DATE) {
            logger.info(tip + "(" + UP_TO_DATE + ")");
        } else if (state == TaskState.PREPARE) {
            logger.info(tip);
            task.execute();
        }
    }

    private void waitCancel() {
        while (true) {
            if (!executing) {
                break;
            }
        }
    }

    private static class TaskTopographer {
        final Map<Task, Integer> inDegreeMap = new HashMap<>();
        final Map<Task, Set<Task>> subTasksMap = new HashMap<>();

        public List<Task> topology(Task finalTask) {
            Set<Task> allTasks = new ArraySet<>();
            collectTasks(finalTask, allTasks);
            for (Task task : allTasks) {
                if (task.getDependency() == null || task.getDependency().isEmpty()) {
                    addNode(task);
                } else {
                    for (Task dependencyTask : task.getDependency().getDependencyTasks()) {
                        addEdge(dependencyTask, task);
                    }
                }
            }
            return topologicalSort();
        }

        private void collectTasks(Task task, Set<Task> result) {
            result.add(task);
            TaskDependency dependency = task.getDependency();
            if (dependency != null) {
                for (Task dependencyTask : dependency.getDependencyTasks()) {
                    collectTasks(dependencyTask, result);
                }
            }
        }

        void addNode(Task task) {
            inDegreeMap.put(task, 0);
        }

        void addEdge(Task parent, Task subTask) {
            Set<Task> subTasks = subTasksMap.get(parent);
            if (subTasks == null) {
                subTasks = new ArraySet<>();
                subTasksMap.put(parent, subTasks);
            }
            subTasks.add(subTask);
            Integer degree = inDegreeMap.get(subTask);
            if (degree == null) {
                degree = 0;
            }
            inDegreeMap.put(subTask, degree + 1);
        }

        int deInDegree(Task task) {
            Integer inDegree = inDegreeMap.get(task);
            if (inDegree == null) {
                return 0;
            } else {
                int newDegree = inDegree - 1;
                inDegreeMap.put(task, newDegree);
                return newDegree;
            }
        }

        List<Task> topologicalSort() {
            List<Task> sortTasks = new ArrayList<>();
            final Queue<Task> queue = new LinkedList<>();
            Set<Map.Entry<Task, Integer>> degrees = inDegreeMap.entrySet();
            for (Map.Entry<Task, Integer> degree : degrees) {
                if (degree.getValue() == 0) {
                    queue.add(degree.getKey());
                }
            }
            // 如果找不到入度为0的Task节点，说明存在循环依赖
            if (queue.isEmpty()) {
                throw new RuntimeException(CIRCULAR_DEPENDENCY);
            }
            while (!queue.isEmpty()) {
                Task task = queue.poll();
                if (task != null) {
                    sortTasks.add(task);
                }
                Set<Task> subTasks = this.subTasksMap.get(task);
                if (subTasks != null) {
                    for (Task subTask : subTasks) {
                        if (deInDegree(subTask) == 0) {
                            queue.add(subTask);
                        }
                    }
                }
            }
            recycle();
            return sortTasks;
        }

        void recycle() {
            inDegreeMap.clear();
            subTasksMap.clear();
        }
    }
}
