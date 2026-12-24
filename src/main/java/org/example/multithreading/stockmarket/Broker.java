package org.example.multithreading.stockmarket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Buys and sells shares on the market. The broker's own state (balance, portfolio, history) is
 * touched only by its thread; read it after the run is over (the market's done signal guarantees visibility).
 */
public class Broker implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Broker.class);

    private final String name;
    private final List<Stock> stocks;
    private final StockMarket stockMarket;
    private final Strategy strategy;
    private final Duration period;
    private final int maxTransactions;

    private final Map<String, Integer> portfolio = new HashMap<>();
    private final List<Trade> tradeHistory = new ArrayList<>();

    private double balance;
    private int transactions;

    public Broker(String name, List<Stock> stocks, StockMarket stockMarket, Strategy strategy,
                  double balance, Duration period, int maxTransactions) {
        this.name            = name;
        this.stocks          = List.copyOf(stocks);
        this.stockMarket     = stockMarket;
        this.strategy        = strategy;
        this.balance         = balance;
        this.period          = period;
        this.maxTransactions = maxTransactions;
    }

    @Override
    public void run() {

        int planned = ThreadLocalRandom.current().nextInt(1, maxTransactions + 1);
        long deadline = System.nanoTime() + period.toNanos();

        log.debug("{} started, plans {} transactions", name, planned);

        try {

            while (transactions < planned
                    && System.nanoTime() < deadline
                    && !stockMarket.isTradingSuspended()) {

                trade();

                Thread.sleep(strategy.pauseMillis());

            }

            log.info("{} finished: {} of {} transactions{}", name, transactions, planned, stockMarket.isTradingSuspended() ? " (trading suspended)" : "");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("{} interrupted after {} of {} transactions", name, transactions, planned);
        }

    }

    private void trade() {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        Stock stock = stocks.get(random.nextInt(stocks.size()));

        int quantity = strategy.quantity();
        int held     = portfolio.getOrDefault(stock.getName(), 0);

        Optional<Trade> trade;

        if (held > 0 && random.nextBoolean()) {
            trade = stockMarket.sell(name, stock, Math.min(quantity, held));
        } else {
            trade = stockMarket.buy(name, stock, quantity, balance);
        }

        trade.ifPresent(this::record);

    }

    private void record(Trade trade) {

        double amount = trade.price() * trade.quantity();

        if (trade.type() == Trade.Type.BUY) {
            balance -= amount;
            portfolio.merge(trade.stock(), trade.quantity(), Integer::sum);
        } else {
            balance += amount;
            portfolio.merge(trade.stock(), -trade.quantity(), Integer::sum);
        }

        tradeHistory.add(trade);
        transactions++;

    }

    public String getName() {
        return name;
    }

    public Strategy getStrategy() {
        return strategy;
    }

    public double getBalance() {
        return balance;
    }

    public int getTransactions() {
        return transactions;
    }

    public Map<String, Integer> getPortfolio() {
        return Map.copyOf(portfolio);
    }

    public List<Trade> getTradeHistory() {
        return List.copyOf(tradeHistory);
    }

}
