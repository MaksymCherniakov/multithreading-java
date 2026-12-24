package org.example.multithreading.stockmarket;

import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class Stock {

    public static final double PRICE_IMPACT = 0.002;
    public static final double MIN_PRICE    = 1.0;

    private static final double MIN_SELL_FACTOR = 0.5;

    public record PriceChange(double oldPrice, double newPrice) {
    }

    private final String name;
    private final ReentrantLock lock = new ReentrantLock();

    private double price;
    private int availableShares;

    public Stock(String name, double price, int availableShares) {
        this.name            = name;
        this.price           = price;
        this.availableShares = availableShares;
    }

    /**
     * Buys {@code quantity} shares at the current price. Rejected (empty result) when there are not
     * enough shares on offer or the cost would exceed {@code maxCost}. A purchase raises the price.
     */
    public Optional<PriceChange> buy(int quantity, double maxCost) {

        lock.lock();

        try {

            if (quantity <= 0 || quantity > availableShares || price * quantity > maxCost) {
                return Optional.empty();
            }

            double oldPrice = price;

            availableShares -= quantity;
            price = oldPrice * (1 + PRICE_IMPACT * quantity);

            return Optional.of(new PriceChange(oldPrice, price));

        } finally {
            lock.unlock();
        }

    }

    public Optional<PriceChange> sell(int quantity) {

        lock.lock();

        try {

            if (quantity <= 0) {
                return Optional.empty();
            }

            double oldPrice = price;

            availableShares += quantity;

            price = Math.max(MIN_PRICE, oldPrice * Math.max(MIN_SELL_FACTOR, 1 - PRICE_IMPACT * quantity));

            return Optional.of(new PriceChange(oldPrice, price));

        } finally {
            lock.unlock();
        }

    }

    public PriceChange applyShock(double factor) {

        lock.lock();
        try {
            double oldPrice = price;

            price = Math.max(MIN_PRICE, oldPrice * factor);

            return new PriceChange(oldPrice, price);
        } finally {
            lock.unlock();
        }

    }

    public String getName() {
        return name;
    }

    public double getPrice() {

        lock.lock();
        try {
            return price;
        } finally {
            lock.unlock();
        }

    }

    public int getAvailableShares() {

        lock.lock();
        try {
            return availableShares;
        } finally {
            lock.unlock();
        }

    }

}
