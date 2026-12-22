package org.example.multithreading.futures;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Callable;

public class ComputationTask implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(ComputationTask.class);

    private final int taskId;

    private final long durationMillis;

    public ComputationTask(int taskId, long durationMillis) {
        this.taskId         = taskId;
        this.durationMillis = durationMillis;
    }

    public int getTaskId() {
        return taskId;
    }

    @Override
    public Integer call() throws InterruptedException {

        log.info("task {} started, sleeps {} ms", taskId, durationMillis);

        Thread.sleep(durationMillis);

        log.info("task {} finished", taskId);

        return taskId * 10;

    }

}
