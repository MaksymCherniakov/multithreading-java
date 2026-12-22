package org.example.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.task", havingValue = "storage")
public class StorageApp implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StorageApp.class);

    private static final int PRODUCERS = 10;
    private static final int PRODUCER_ITERATIONS = 100;
    private static final int CONSUMERS = 2;
    private static final int CONSUMER_ITERATIONS = 460;

    private static final int CORE_POOL_SIZE = CONSUMERS;
    private static final int MAX_POOL_SIZE = PRODUCERS + CONSUMERS;
    private static final long KEEP_ALIVE_SECONDS = 5;

    private final boolean logThreadActivity;
    private final boolean addDelay;

    public StorageApp(@Value("${storage.logThreadActivity:false}") boolean logThreadActivity,
                      @Value("${storage.addDelay:false}") boolean addDelay) {
        this.logThreadActivity = logThreadActivity;
        this.addDelay  = addDelay;
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        ItemStorage storage = logThreadActivity ? new LoggingStorage(new Storage()) : new Storage();

        if (addDelay) {
            Thread.sleep(15000); // time to attach VisualVM
        }

        run(storage, addDelay);

        System.out.println("Items in storage: " + storage.getItemsNumber());

    }

    static void run(ItemStorage storage) throws InterruptedException {
        run(storage, false);
    }

    static void run(ItemStorage storage, boolean addDelay) throws InterruptedException {

        CountDownLatch startSignal = new CountDownLatch(1);

        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE_SECONDS, TimeUnit.SECONDS,
                new SynchronousQueue<>());

        for (int i = 0; i < PRODUCERS; i++) {
            executor.execute(
                    new Producer(storage, PRODUCER_ITERATIONS, startSignal, addDelay)
            );
        }

        for (int i = 0; i < CONSUMERS; i++) {
            executor.execute(
                    new Consumer(storage, CONSUMER_ITERATIONS, startSignal, addDelay)
            );
        }

        startSignal.countDown();

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        log.info("pool finished: largestPoolSize={}, completedTasks={}",
                executor.getLargestPoolSize(), executor.getCompletedTaskCount());

    }

}
