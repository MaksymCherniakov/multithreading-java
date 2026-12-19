package org.example.multithreading;

import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

@Component
public class StorageApp implements ApplicationRunner {

    private static final int PRODUCERS = 10;
    private static final int PRODUCER_ITERATIONS = 100;
    private static final int CONSUMERS = 2;
    private static final int CONSUMER_ITERATIONS = 460;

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

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < PRODUCERS; i++) {
            threads.add(
                    new Thread(
                            new Producer(storage, PRODUCER_ITERATIONS, startSignal, addDelay), "producer-" + (i + 1)
                    )
            );
        }

        for (int i = 0; i < CONSUMERS; i++) {
            threads.add(
                    new Thread(
                            new Consumer(storage, CONSUMER_ITERATIONS, startSignal, addDelay), "consumer-" + (i + 1)
                    )
            );
        }

        for (Thread thread : threads) {
            thread.start();
        }

        startSignal.countDown();

        for (Thread thread : threads) {
            thread.join();
        }
    }

}
