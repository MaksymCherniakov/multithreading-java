package org.example.multithreading.stockmarket;

import java.time.Instant;

public record Trade(String broker, String stock, Type type, int quantity, double price, Instant time) {

    public enum Type {
        BUY, SELL
    }

}
