package org.example.multithreading.stockmarket;

import java.util.concurrent.ThreadLocalRandom;

public enum Strategy {

    AGGRESSIVE(5, 20, 5, 30),
    CONSERVATIVE(1, 5, 30, 100);

    private final int minQuantity;
    private final int maxQuantity;
    private final int minPauseMillis;
    private final int maxPauseMillis;

    Strategy(int minQuantity, int maxQuantity, int minPauseMillis, int maxPauseMillis) {
        this.minQuantity    = minQuantity;
        this.maxQuantity    = maxQuantity;
        this.minPauseMillis = minPauseMillis;
        this.maxPauseMillis = maxPauseMillis;
    }

    public int quantity() {
        return ThreadLocalRandom.current().nextInt(minQuantity, maxQuantity + 1);
    }

    public long pauseMillis() {
        return ThreadLocalRandom.current().nextInt(minPauseMillis, maxPauseMillis + 1);
    }

}
