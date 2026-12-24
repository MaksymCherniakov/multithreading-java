package org.example.multithreading.stockmarket;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Simulates external events: a crisis hits all stocks, good news lifts one. */
class MarketEvents implements Runnable {

    private static final int MIN_PAUSE_MILLIS = 150;
    private static final int MAX_PAUSE_MILLIS = 400;

    private static final double NEWS_CHANCE = 0.25;

    private static final double MIN_CRISIS_FACTOR = 0.7;
    private static final double MAX_CRISIS_FACTOR = 0.9;
    private static final double MIN_NEWS_FACTOR   = 1.05;
    private static final double MAX_NEWS_FACTOR   = 1.15;

    private final StockMarket market;
    private final double crisisChance;

    MarketEvents(StockMarket market, double crisisChance) {
        this.market       = market;
        this.crisisChance = crisisChance;
    }

    @Override
    public void run() {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        try {

            while (true) {

                Thread.sleep(random.nextInt(MIN_PAUSE_MILLIS, MAX_PAUSE_MILLIS + 1));

                if (market.isTradingSuspended()) {
                    return;
                }

                double roll = random.nextDouble();

                if (roll < crisisChance) {
                    lowerAllPrices(random.nextDouble(MIN_CRISIS_FACTOR, MAX_CRISIS_FACTOR));
                } else if (roll < crisisChance + NEWS_CHANCE) {
                    raiseRandomPrice(random.nextDouble(MIN_NEWS_FACTOR, MAX_NEWS_FACTOR));
                }

            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    /** Crisis: every stock price is multiplied by the same factor (< 1). */
    private void lowerAllPrices(double factor) {

        for (Stock stock : market.getStocks()) {
            market.applyShock(stock, factor, "crisis");
        }

    }

    /** Positive news: the price of one random stock is multiplied by the factor (> 1). */
    private void raiseRandomPrice(double factor) {

        List<Stock> stocks = market.getStocks();
        Stock stock = stocks.get(ThreadLocalRandom.current().nextInt(stocks.size()));

        market.applyShock(stock, factor, "positive news");

    }

}
