package org.example.multithreading;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StorageApp implements ApplicationRunner {

    private static final int PRODUCERS = 10;
    private static final int PRODUCER_ITERATIONS = 100;
    private static final int CONSUMERS = 2;
    private static final int CONSUMER_ITERATIONS = 460;

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        Storage storage = new Storage();

        Thread.sleep(15000);

        run(storage);

        System.out.println("Items in storage: " + storage.getItemsNumber());

    }

    static void run(Storage storage) throws InterruptedException {

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < PRODUCERS; i++) {
            threads.add(
                    new Thread(
                            new Producer(storage, PRODUCER_ITERATIONS), "producer-" + (i + 1)
                    )
            );
        }

        for (int i = 0; i < CONSUMERS; i++) {
            threads.add(
                    new Thread(
                            new Consumer(storage, CONSUMER_ITERATIONS), "consumer-" + (i + 1)
                    )
            );
        }

        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

}
