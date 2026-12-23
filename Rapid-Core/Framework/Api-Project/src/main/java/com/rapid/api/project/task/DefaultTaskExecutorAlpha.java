package com.rapid.api.project.task;

import static com.rapid.util.android.LocaleUtils.isChinese;

import android.annotation.SuppressLint;

import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Consumer2;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 基础Task执行器测试版
 */
public class DefaultTaskExecutorAlpha implements TaskExecutor {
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
    private volatile boolean interrupted;
    private volatile boolean executing;

    public DefaultTaskExecutorAlpha(Project project, Logger logger) {
        this(project, ProjectVariant.DEBUG, logger);
    }

    public DefaultTaskExecutorAlpha(Project project, ProjectVariant variant, Logger logger) {
        this.project = project;
        this.variant = variant;
        this.logger = logger;
    }

    private void waitTasks(List<Task> tasks) throws TaskInterruptError {
        for (Task task : tasks) {
            if (interrupted) {
                break;
            }
            executeInternal(task);
        }
    }

    private void executeInternal(Task task) throws TaskInterruptError {
        if (task == null) {
            return;
        }
        TaskDependency dependency = task.getDependency();
        if (dependency != null) {
            waitTasks(dependency.getDependencyTasks());
        }
        this.currentTask = task;
        if (listener != null) {
            listener.onStart(task);
        }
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
        if (listener != null) {
            listener.onFinish(task);
        }
    }

    private void waitCancel() {
        while (true) {
            if (!executing) {
                break;
            }
        }
    }

    private void executeSingleTask(Task task, Consumer<Task> onFinished, Consumer2<Task, Throwable> onFailed) {
        try {
            if (listener != null) {
                listener.onStart(task);
            }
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
            onFinished.accept(task);
            if (listener != null) {
                listener.onFinish(task);
            }
        } catch (Throwable e) {
            onFailed.accept(task, e);
        }
    }

    private void executeWithParallelSchedule(Task finalTask, ExecutorService executor) throws Throwable {
        TopologicalTaskTracker tracker = new TopologicalTaskTracker(finalTask);
        Queue<Throwable> exceptions = new ConcurrentLinkedQueue<>();
        Object lock = new Object();
        AtomicInteger runningCount = new AtomicInteger(0);
        Consumer<Task> onTaskFinished = (finishedTask) -> {
          synchronized (lock) {
              tracker.onTaskFinished(finishedTask);
              runningCount.getAndDecrement();
              lock.notify();
          }
        };
        Consumer2<Task, Throwable> onTaskFailed = (task, throwable) -> {
            synchronized (lock) {
                exceptions.offer(throwable);
                runningCount.getAndDecrement();
                lock.notify();
                if (throwable instanceof TaskInterruptError) {
                    logger.warning(TASK + ": " + project.getName()
                            + " ==> " + task.getName() + " " + EXECUTION_INTERRUPT);
                } else {
                    throwable.printStackTrace();
                    logger.error(TASK + ": " + project.getName()
                            + " ==> " + task.getName() + " " + EXECUTION_FAIL);
                    logger.trace(throwable);
                }
            }
        };
        // scheduling loop
        while (!interrupted) {
            synchronized (lock) {
                if (!exceptions.isEmpty()) {
                    break;
                }
                Task readyTask = tracker.pollOneTask();
                if (readyTask != null) {
                    runningCount.getAndIncrement();
                    executor.execute(() -> executeSingleTask(readyTask, onTaskFinished, onTaskFailed));
                } else {
                    if (tracker.getFinishedTaskCount() == tracker.getTotalTaskCount()) {
                        // all tasks done
                        break;
                    }
                    if (runningCount.get() == 0) {
                        // circular dependency exists
                        logger.error(TASK + ": " + project.getName()
                                + " ==> " + currentTask.getName() + " " + CIRCULAR_DEPENDENCY);
                        break;
                    }
                    // wait for any task to exit / check interruption
                    lock.wait(50);
                }
            }
        }
        if (interrupted || !exceptions.isEmpty()) {
            // set interrupted signal for each worker
            executor.shutdownNow();
        }
        // select most serious error
        Throwable mostSeriousError = exceptions.poll();
        while (true) {
            Throwable e = exceptions.poll();
            if (e == null) {
                break;
            }
            if (mostSeriousError instanceof TaskInterruptError && !(e instanceof TaskInterruptError)) {
                mostSeriousError = e;
            }
        }
        if (mostSeriousError != null) {
            throw mostSeriousError;
        }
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
        ExecutorService service = new ThreadPoolExecutor(2, Math.max(2, Runtime.getRuntime().availableProcessors()), 1, TimeUnit.MINUTES, new LinkedBlockingDeque<>());
        service.execute(() -> {
            waitCancel();
            this.startTime = System.currentTimeMillis();
            this.executing = true;
            this.interrupted = false;
            ExecutorResult result = ExecutorResult.SUCCESS;
            try {
                executeWithParallelSchedule(task, service);
            } catch (TaskInterruptError e) {
                result = ExecutorResult.INTERRUPT;
            } catch (Throwable e) {
                result = ExecutorResult.FAIL;
            }
            if (listener != null) {
                listener.onResult(result, getTime());
            }
            this.executing = false;
            service.shutdown();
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
        return null;
    }
}
