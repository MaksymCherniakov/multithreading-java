package org.example.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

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

            long start = System.nanoTime();
            log.debug("started, {} iterations", iterations);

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

            log.info("finished {} iterations in {} ms", done, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("interrupted after {} of {} iterations", done, iterations);
        }

    }

}
