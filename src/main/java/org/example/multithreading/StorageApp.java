package org.example.multithreading;

import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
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

    private final boolean logging;
    private final boolean pauses;

    public StorageApp(@Value("${storage.logging:false}") boolean logging,
                      @Value("${storage.pauses:false}") boolean pauses) {
        this.logging = logging;
        this.pauses  = pauses;
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        Storage storage = new Storage(logging);

        if (pauses) {
            Thread.sleep(15000); // time to attach VisualVM
        }

        run(storage, pauses);

        System.out.println("Items in storage: " + storage.getItemsNumber());

    }

    static void run(Storage storage) throws InterruptedException {
        run(storage, false);
    }

    static void run(Storage storage, boolean pauses) throws InterruptedException {

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < PRODUCERS; i++) {
            threads.add(
                    new Thread(
                            new Producer(storage, PRODUCER_ITERATIONS, pauses), "producer-" + (i + 1)
                    )
            );
        }

        for (int i = 0; i < CONSUMERS; i++) {
            threads.add(
                    new Thread(
                            new Consumer(storage, CONSUMER_ITERATIONS, pauses), "consumer-" + (i + 1)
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
