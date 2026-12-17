package org.example.multithreading;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StorageTest {

    @RepeatedTest(15)
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void storageShouldContain80ItemsAfterAllThreadsFinish() throws InterruptedException {
        Storage storage = new Storage();

        StorageApp.run(storage);

        assertEquals(80, storage.getItemsNumber());
    }

}
