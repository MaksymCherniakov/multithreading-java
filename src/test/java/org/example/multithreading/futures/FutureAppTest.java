package org.example.multithreading.futures;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FutureAppTest {

    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenShortTask_whenGetWithTimeout_thenReturnsTaskIdTimesTen()
            throws InterruptedException, ExecutionException, TimeoutException {

        Future<Integer> future = executor.submit(new ComputationTask(7, 100));

        assertEquals(70, future.get(1, TimeUnit.SECONDS));

    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenLongTask_whenGetWithShortTimeout_thenThrowsTimeoutException() {

        Future<Integer> future = executor.submit(new ComputationTask(1, 2000));

        assertThrows(TimeoutException.class, () -> future.get(100, TimeUnit.MILLISECONDS));

        future.cancel(true);

        assertTrue(future.isCancelled());

    }

    @Test
    void givenTaskFinishedRightAfterTimeout_whenAwaitResult_thenResultKeptAndNotCounted() throws InterruptedException {

        Map<Integer, Integer> results = new LinkedHashMap<>();

        boolean canceled = FutureApp.awaitResult(new FinishedAfterTimeoutFuture(70), 7, 100, results);

        assertFalse(canceled);
        assertEquals(Map.of(7, 70), results);

    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenLongTask_whenAwaitResult_thenCanceledAndNoResult() throws InterruptedException {

        Future<Integer> future = executor.submit(new ComputationTask(1, 2000));
        Map<Integer, Integer> results = new LinkedHashMap<>();

        boolean canceled = FutureApp.awaitResult(future, 1, 100, results);

        assertTrue(canceled);
        assertTrue(future.isCancelled());
        assertTrue(results.isEmpty());

    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenFastAndSlowTasks_whenRun_thenSlowTaskIsCanceled() throws InterruptedException {

        FutureApp.FutureResults futureResults = FutureApp.run(List.of(100L, 2000L), 500);

        assertEquals(Map.of(1, 10), futureResults.results());
        assertEquals(1, futureResults.canceled());

    }

    @Test
    void givenFutureResults_whenSourceMapChangedOrModified_thenResultsStayImmutable() {

        Map<Integer, Integer> source = new LinkedHashMap<>(Map.of(1, 10));

        FutureApp.FutureResults futureResults = new FutureApp.FutureResults(source, 0);

        source.put(2, 20);

        assertEquals(Map.of(1, 10), futureResults.results());
        assertThrows(UnsupportedOperationException.class, () -> futureResults.results().put(3, 30));

    }

    /** Reproduces the race: get(timeout) times out, but the task completes before cancel() is called. */
    private static class FinishedAfterTimeoutFuture implements Future<Integer> {

        private final int result;

        FinishedAfterTimeoutFuture(int result) {
            this.result = result;
        }

        @Override
        public Integer get(long timeout, TimeUnit unit) throws TimeoutException {
            throw new TimeoutException();
        }

        @Override
        public Integer get() {
            return result;
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return false; // already completed
        }

        @Override
        public boolean isCancelled() {
            return false;
        }

        @Override
        public boolean isDone() {
            return true;
        }

    }

}
