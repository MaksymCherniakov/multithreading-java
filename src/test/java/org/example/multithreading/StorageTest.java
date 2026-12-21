package org.example.multithreading;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageTest {

    @RepeatedTest(15)
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenProducersAndConsumers_whenAllThreadsFinish_thenStorageContains80Items() throws InterruptedException {
        Storage storage = new Storage();

        StorageApp.run(storage);

        assertEquals(80, storage.getItemsNumber());
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenEmptyStorage_whenRemoveItem_thenWaitsUntilItemAdded() throws InterruptedException {

        Storage storage = new Storage();
        Thread remover = new Thread(storage::removeItem);

        remover.start();
        waitUntilWaiting(remover);

        assertEquals(Storage.MIN_VALUE, storage.getItemsNumber());
        assertTrue(remover.isAlive());

        storage.addItem();
        remover.join();

        assertEquals(Storage.MIN_VALUE, storage.getItemsNumber());

    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenFullStorage_whenAddItem_thenWaitsUntilItemRemoved() throws InterruptedException {

        Storage storage = fullStorage();
        Thread adder = new Thread(storage::addItem);

        adder.start();
        waitUntilWaiting(adder);

        assertEquals(Storage.MAX_VALUE, storage.getItemsNumber());
        assertTrue(adder.isAlive());

        storage.removeItem();
        adder.join();

        assertEquals(Storage.MAX_VALUE, storage.getItemsNumber());

    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void givenWaitingRemoveItem_whenInterrupted_thenStopsAndStorageUnchanged() throws InterruptedException {

        Storage storage = new Storage();
        Thread remover = new Thread(storage::removeItem);

        remover.start();
        waitUntilWaiting(remover);
        remover.interrupt();
        remover.join();

        assertFalse(remover.isAlive());
        assertEquals(Storage.MIN_VALUE, storage.getItemsNumber());

    }

    @Test
    void givenEmptyStorage_whenFilledToMax_thenHoldsMaxValue() {

        Storage storage = fullStorage();

        assertEquals(Storage.MAX_VALUE, storage.getItemsNumber());

    }

    @Test
    void givenNewStorage_whenCheckState_thenIsEmptyAndNotFull() {

        Storage storage = new Storage();

        assertTrue(storage.isEmpty());
        assertFalse(storage.isFull());

    }

    @Test
    void givenFilledStorage_whenCheckState_thenIsFullAndNotEmpty() {

        Storage storage = fullStorage();

        assertTrue(storage.isFull());
        assertFalse(storage.isEmpty());

    }

    @Test
    void givenStorageWithOneItem_whenCheckState_thenIsNeitherEmptyNorFull() {

        Storage storage = new Storage();
        storage.addItem();

        assertFalse(storage.isEmpty());
        assertFalse(storage.isFull());

    }

    private Storage fullStorage() {

        Storage storage = new Storage();
        for (int i = 0; i < Storage.MAX_VALUE; i++) {
            storage.addItem();
        }
        return storage;

    }

    private void waitUntilWaiting(Thread thread) throws InterruptedException {
        while (thread.getState() != Thread.State.WAITING) {
            Thread.sleep(10);
        }
    }

}
