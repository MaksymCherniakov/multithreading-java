package org.example.multithreading;

public class Consumer implements Runnable {

    private final Storage storage;
    private final int iterations;
    private final boolean addDelay;

    public Consumer(Storage storage, int iterations) {
        this(storage, iterations, false);
    }

    public Consumer(Storage storage, int iterations, boolean addDelay) {
        this.storage    = storage;
        this.iterations = iterations;
        this.addDelay     = addDelay;
    }

    @Override
    public void run() {

        for (int i = 0; i < iterations; i++) {

            storage.remove();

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
