package org.example.multithreading.stockmarket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

public class StockMarket {

    private static final Logger log = LoggerFactory.getLogger(StockMarket.class);

    public static final double CRASH_DROP = 0.2;

    public record MarketResult(double index, boolean tradingSuspended, boolean finishedInTime) {
    }

    private final List<Stock> stocks;
    private final ExecutorService executor;
    private final double initialIndex;
    private final double indexThreshold;
    private final double crisisChance;

    private final ReentrantLock indexLock = new ReentrantLock();
    private final AtomicBoolean tradingSuspended = new AtomicBoolean();

    private volatile double index;

    public StockMarket(List<Stock> stocks, ExecutorService executor, double crisisChance) {
        this.stocks         = List.copyOf(stocks);
        this.executor       = executor;
        this.crisisChance   = crisisChance;
        this.index          = averagePrice();
        this.initialIndex   = index;
        this.indexThreshold = initialIndex * (1 - CRASH_DROP);
    }

    public MarketResult open(List<Broker> brokers, Duration timeout) throws InterruptedException {

        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal  = new CountDownLatch(brokers.size());

        log.info("market opened: index={}, threshold={}, brokers={}", fmt(index), fmt(indexThreshold), brokers.size());

        for (Broker broker : brokers) {
            executor.execute(() -> {
                try {
                    startSignal.await();
                    broker.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneSignal.countDown();
                }
            });
        }

        MarketEvents events = new MarketEvents(this, crisisChance);

        executor.execute(() -> {
            try {
                startSignal.await();
                events.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        boolean finishedInTime;

        try {
            startSignal.countDown();
            finishedInTime = doneSignal.await(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } finally {
            executor.shutdownNow();
        }

        executor.awaitTermination(1, TimeUnit.MINUTES);

        if (!finishedInTime) {
            log.warn("brokers did not finish within {}, interrupted", timeout);
        }

        log.info("market closed: index={}, suspended={}", fmt(index), tradingSuspended.get());

        return new MarketResult(index, tradingSuspended.get(), finishedInTime);

    }

    public Optional<Trade> buy(String broker, Stock stock, int quantity, double maxCost) {

        if (tradingSuspended.get()) {
            return Optional.empty();
        }

        Optional<Stock.PriceChange> change = stock.buy(quantity, maxCost);

        return change.map(c -> completed(broker, stock, Trade.Type.BUY, quantity, c));

    }

    public Optional<Trade> sell(String broker, Stock stock, int quantity) {

        if (tradingSuspended.get()) {
            return Optional.empty();
        }

        Optional<Stock.PriceChange> change = stock.sell(quantity);

        return change.map(c -> completed(broker, stock, Trade.Type.SELL, quantity, c));

    }

    public void applyShock(Stock stock, double factor, String reason) {

        Stock.PriceChange change = stock.applyShock(factor);

        log.info("EVENT {} {}: price {} -> {}", reason, stock.getName(), fmt(change.oldPrice()), fmt(change.newPrice()));

        updateIndex();

    }

    public double updateIndex() {

        indexLock.lock();
        try {
            double oldIndex = index;

            index = averagePrice();

            log.info("index {} -> {}", fmt(oldIndex), fmt(index));

            if (isMarketCrashed() && tradingSuspended.compareAndSet(false, true)) {
                log.warn("MARKET CRASH: index {} is below threshold {}, trading suspended",
                        fmt(index), fmt(indexThreshold));
            }

            return index;
        } finally {
            indexLock.unlock();
        }

    }

    public boolean isMarketCrashed() {
        return index < indexThreshold;
    }

    public boolean isTradingSuspended() {
        return tradingSuspended.get();
    }

    public double getIndex() {
        return index;
    }

    public double getInitialIndex() {
        return initialIndex;
    }

    public double getIndexThreshold() {
        return indexThreshold;
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    private Trade completed(String broker, Stock stock, Trade.Type type, int quantity, Stock.PriceChange change) {

        log.info("{} {} {} x{} @ {}, price now {}", broker, type, stock.getName(), quantity,
                fmt(change.oldPrice()), fmt(change.newPrice()));


        updateIndex();

        return new Trade(broker, stock.getName(), type, quantity, change.oldPrice(), Instant.now());

    }

    private double averagePrice() {

        double totalStockPrice = 0;

        for (Stock stock : stocks) {
            totalStockPrice += stock.getPrice();
        }

        return totalStockPrice / stocks.size();

    }

    static String fmt(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

}
