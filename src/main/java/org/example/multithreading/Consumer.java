package org.example.multithreading;

import java.util.concurrent.CountDownLatch;

public class Consumer extends StorageWorker {

    public Consumer(ItemStorage storage, int iterations, CountDownLatch startSignal, boolean addDelay) {
        super(storage, iterations, startSignal, addDelay);
    }

    @Override
    protected void doOperation() throws InterruptedException {
        storage.removeItem();
    }

}
