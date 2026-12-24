package org.example.multithreading.futures;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@ConditionalOnProperty(name = "app.task", havingValue = "futures", matchIfMissing = true)
public class FutureApp implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FutureApp.class);

    private static final int POOL_SIZE      = 4;
    private static final int TASKS          = 5;
    private static final int MIN_SECONDS    = 1;
    private static final int MAX_SECONDS    = 6;

    private static final long TIMEOUT_SECONDS = 3;

    public record FutureResults(Map<Integer, Integer> results, int canceled) {

        public FutureResults {
            results = Collections.unmodifiableMap(new LinkedHashMap<>(results));
        }

    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        List<Long> durationsMillis = new ArrayList<>();
        for (int i = 0; i < TASKS; i++) {

            long seconds = ThreadLocalRandom.current().nextInt(MIN_SECONDS, MAX_SECONDS + 1);

            durationsMillis.add(TimeUnit.SECONDS.toMillis(seconds));

        }

        FutureResults futureResults = run(durationsMillis, TimeUnit.SECONDS.toMillis(TIMEOUT_SECONDS));

        System.out.println("Results: " + futureResults.results() + ", canceled: " + futureResults.canceled());

    }

    static FutureResults run(List<Long> durationsMillis, long timeoutMillis) throws InterruptedException {

        ThreadPoolExecutor executor = new ThreadPoolExecutor(POOL_SIZE, POOL_SIZE, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());

        List<ComputationTask> tasks = new ArrayList<>();
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 0; i < durationsMillis.size(); i++) {

            ComputationTask task = new ComputationTask(i + 1, durationsMillis.get(i));

            tasks.add(task);

            futures.add(
                    executor.submit(task)
            );

        }

        Map<Integer, Integer> results = new LinkedHashMap<>();

        int canceled = 0;

        try {

            for (int i = 0; i < futures.size(); i++) {

                int taskId = tasks.get(i).getTaskId();

                if (awaitResult(futures.get(i), taskId, timeoutMillis, results)) {
                    canceled++;
                }

                logActivity(executor, canceled);

            }

        } catch (InterruptedException interruptedException) {

            Thread.currentThread().interrupt();

            log.warn("interrupted while waiting for results, canceling remaining tasks");

            futures.forEach(future -> future.cancel(true));

            throw interruptedException;

        } finally {
            executor.shutdown();
        }

        executor.awaitTermination(1, TimeUnit.MINUTES);

        log.info("pool finished");
        logActivity(executor, canceled);

        return new FutureResults(results, canceled);

    }

    /**
     * Waits for the task result and stores it. On timeout the task is canceled.
     *
     * @return true only if the task was really canceled
     */
    static boolean awaitResult(Future<Integer> future, int taskId, long timeoutMillis,
                               Map<Integer, Integer> results) throws InterruptedException {

        try {

            try {
                storeResult(results, taskId, future.get(timeoutMillis, TimeUnit.MILLISECONDS));
            } catch (TimeoutException e) {

                if (future.cancel(true)) {
                    log.warn("task {} timed out after {} ms, canceled", taskId, timeoutMillis);
                    return true;
                }
                storeResult(results, taskId, future.get());
            }

        } catch (ExecutionException e) {
            log.error("task {} failed", taskId, e.getCause());
        }

        return false;

    }

    private static void storeResult(Map<Integer, Integer> results, int taskId, int result) {

        results.put(taskId, result);

        log.info("task {} result: {}", taskId, result);

    }

    private static void logActivity(ThreadPoolExecutor executor, int canceled) {
        log.info("active={}, completed={}, canceled={}",
                executor.getActiveCount(), executor.getCompletedTaskCount(), canceled);
    }

}
