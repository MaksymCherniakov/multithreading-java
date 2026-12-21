package org.example.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

public class Consumer implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Consumer.class);

    private final ItemStorage storage;
    private final int iterations;
    private final CountDownLatch startSignal;
    private final boolean addDelay;

    public Consumer(ItemStorage storage, int iterations, CountDownLatch startSignal, boolean addDelay) {
        this.storage     = storage;
        this.iterations  = iterations;
        this.startSignal = startSignal;
        this.addDelay    = addDelay;
    }

    @Override
    public void run() {

        int done = 0;

        try {
            startSignal.await();

            for (; done < iterations; done++) {

                storage.removeItem();

                if (addDelay) {
                    // for profiling: busy work (shows as Running) ...
                    long end = System.nanoTime() + 100_000_000L;
                    while (System.nanoTime() < end) {
                        // spin
                    }

                    // ... followed by a pause (shows as Sleeping)
                    Thread.sleep(100);
                }

            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("interrupted after {} of {} iterations", done, iterations);
        }

    }

}
