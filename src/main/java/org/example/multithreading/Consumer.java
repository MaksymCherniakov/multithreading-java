package org.example.multithreading;

import java.util.concurrent.CountDownLatch;

public class Consumer implements Runnable {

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

        try {
            startSignal.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        for (int i = 0; i < iterations; i++) {

            storage.removeItem();

            if (addDelay) {
                // for profiling: busy work (shows as Running) ...
                long end = System.nanoTime() + 100_000_000L;
                while (System.nanoTime() < end) {
                    // spin
                }

                // ... followed by a pause (shows as Sleeping)
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

        }

    }

}
