package org.example.multithreading.stockmarket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@ConditionalOnProperty(name = "app.task", havingValue = "stockmarket")
public class StockMarketApp implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StockMarketApp.class);

    private static final int BROKERS                    = 8;
    private static final int SHARES_PER_STOCK           = 1000;
    private static final int MAX_TRANSACTIONS           = 100;
    private static final int PROFILING_MAX_TRANSACTIONS = 1000;

    private static final double BROKER_BALANCE = 10_000;

    private static final Duration TRADING_PERIOD    = Duration.ofSeconds(10);
    private static final Duration PROFILING_PERIOD  = Duration.ofSeconds(60);

    private final boolean virtualThreads;
    private final boolean addDelay;

    private final double crisisChance;

    public StockMarketApp(@Value("${market.virtualThreads:false}") boolean virtualThreads,
                          @Value("${market.addDelay:false}") boolean addDelay,
                          @Value("${market.crisisChance:0.2}") double crisisChance) {
        this.virtualThreads = virtualThreads;
        this.addDelay       = addDelay;
        this.crisisChance   = crisisChance;
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        if (addDelay) {
            Thread.sleep(15000); // time to attach VisualVM
        }

        List<Stock> stocks = List.of(
                new Stock("AAPL", 150, SHARES_PER_STOCK),
                new Stock("MSFT", 300, SHARES_PER_STOCK),
                new Stock("GOOG", 140, SHARES_PER_STOCK),
                new Stock("AMZN", 180, SHARES_PER_STOCK),
                new Stock("TSLA", 250, SHARES_PER_STOCK));

        ExecutorService executor = newExecutor(virtualThreads, BROKERS + 1);

        StockMarket market = new StockMarket(stocks, executor, crisisChance);

        int maxTransactions = addDelay ? PROFILING_MAX_TRANSACTIONS : MAX_TRANSACTIONS;

        Duration period = addDelay ? PROFILING_PERIOD : TRADING_PERIOD;

        List<Broker> brokers = new ArrayList<>();
        for (int i = 1; i <= BROKERS; i++) {
            Strategy strategy = i % 2 == 0 ? Strategy.AGGRESSIVE : Strategy.CONSERVATIVE;
            brokers.add(new Broker("Broker-" + i, stocks, market, strategy, BROKER_BALANCE, period, maxTransactions));
        }

        StockMarket.MarketResult result = market.open(brokers, period.plusSeconds(30));

        log.info("Index: {} -> {} (threshold {}), trading suspended: {}",
                StockMarket.fmt(market.getInitialIndex()), StockMarket.fmt(result.index()),
                StockMarket.fmt(market.getIndexThreshold()), result.tradingSuspended());

        for (Stock stock : stocks) {
            log.info("{}: price {}, available {}",
                    stock.getName(), StockMarket.fmt(stock.getPrice()), stock.getAvailableShares()
            );
        }

        for (Broker broker : brokers) {
            log.info("{} [{}]: transactions {}, balance {}",
                    broker.getName(), broker.getStrategy(), broker.getTransactions(), StockMarket.fmt(broker.getBalance())
            );
        }

    }

    static ExecutorService newExecutor(boolean virtualThreads, int threads) {

        if (virtualThreads) {
            return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("market-", 0).factory());
        }

        AtomicInteger counter = new AtomicInteger();

        return new ThreadPoolExecutor(threads, threads, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(),
                runnable -> new Thread(runnable, "market-" + counter.getAndIncrement()));

    }

}
