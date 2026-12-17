package org.example.multithreading;

import org.springframework.boot.ApplicationArguments;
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

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        Storage storage = new Storage();

        run(storage);

        System.out.println("Items in storage: " + storage.getItemsNumber());

    }

    static void run(Storage storage) throws InterruptedException {

        CountDownLatch startSignal = new CountDownLatch(1);

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < PRODUCERS; i++) {
            threads.add(
                    newThread(
                            new Producer(storage, PRODUCER_ITERATIONS), startSignal, "producer-" + (i + 1)
                    )
            );
        }
        for (int i = 0; i < CONSUMERS; i++) {
            threads.add(
                    newThread(
                            new Consumer(storage, CONSUMER_ITERATIONS), startSignal, "consumer-" + (i + 1)
                    )
            );
        }

        threads.forEach(Thread::start);
        startSignal.countDown();

        for (Thread thread : threads) {
            thread.join();
        }
    }

    private static Thread newThread(Runnable task, CountDownLatch startSignal, String name) {
        return new Thread(() -> {
            try {
                startSignal.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            task.run();
        }, name);
    }

}
