package org.example.multithreading.stockmarket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockMarketTest {

    private static final int SHARES = 1000;

    private ExecutorService executor;

    @AfterEach
    void tearDown() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    @Test
    void givenStocks_whenCreated_thenIndexIsAveragePrice() {

        StockMarket market = newMarket(false, new Stock("A", 100, SHARES), new Stock("B", 200, SHARES));

        assertEquals(150, market.getIndex(), 1e-9);
        assertEquals(120, market.getIndexThreshold(), 1e-9);

    }

    @Test
    void givenSharpDrop_whenUpdateIndex_thenTradingSuspended() {

        Stock a = new Stock("A", 100, SHARES);
        Stock b = new Stock("B", 200, SHARES);
        StockMarket market = newMarket(false, a, b);

        a.applyShock(0.5);
        b.applyShock(0.5);
        market.updateIndex();

        assertEquals(75, market.getIndex(), 1e-9);
        assertTrue(market.isMarketCrashed());
        assertTrue(market.isTradingSuspended());

    }

    @Test
    void givenSmallDrop_whenUpdateIndex_thenTradingContinues() {

        Stock a = new Stock("A", 100, SHARES);
        StockMarket market = newMarket(false, a);

        a.applyShock(0.9);
        market.updateIndex();

        assertFalse(market.isMarketCrashed());
        assertFalse(market.isTradingSuspended());

    }

    @Test
    void givenSuspendedTrading_whenBuy_thenRejected() {

        Stock a = new Stock("A", 100, SHARES);
        StockMarket market = newMarket(false, a);

        market.applyShock(a, 0.5, "test crisis");

        assertTrue(market.isTradingSuspended());
        assertTrue(market.buy("broker", a, 1, Double.MAX_VALUE).isEmpty());
        assertTrue(market.sell("broker", a, 1).isEmpty());
        assertEquals(SHARES, a.getAvailableShares());

    }

    @RepeatedTest(5)
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void givenBrokers_whenTradeConcurrently_thenSharesAreConservedAndIndexIsConsistent() throws InterruptedException {
        runConcurrentTrading(false);
    }

    @RepeatedTest(5)
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void givenBrokersOnVirtualThreads_whenTradeConcurrently_thenSharesAreConservedAndIndexIsConsistent() throws InterruptedException {
        runConcurrentTrading(true);
    }

    private void runConcurrentTrading(boolean virtualThreads) throws InterruptedException {

        List<Stock> stocks = List.of(new Stock("A", 100, SHARES), new Stock("B", 200, SHARES), new Stock("C", 50, SHARES));
        int brokersCount = 8;

        executor = StockMarketApp.newExecutor(virtualThreads, brokersCount + 1);
        StockMarket market = new StockMarket(stocks, executor, 0.2);

        List<Broker> brokers = new ArrayList<>();
        for (int i = 0; i < brokersCount; i++) {
            brokers.add(new Broker("Broker-" + i, stocks, market,
                    i % 2 == 0 ? Strategy.AGGRESSIVE : Strategy.CONSERVATIVE,
                    10_000, Duration.ofSeconds(5), 30));
        }

        StockMarket.MarketResult result = market.open(brokers, Duration.ofSeconds(20));

        assertTrue(result.finishedInTime());

        for (Stock stock : stocks) {
            int held = brokers.stream().mapToInt(b -> b.getPortfolio().getOrDefault(stock.getName(), 0)).sum();

            assertEquals(SHARES, stock.getAvailableShares() + held, "shares of " + stock.getName());
        }

        for (Broker broker : brokers) {
            assertEquals(broker.getTransactions(), broker.getTradeHistory().size());
        }

        double averagePrice = stocks.stream().mapToDouble(Stock::getPrice).average().orElseThrow();

        assertEquals(averagePrice, market.getIndex(), 1e-9);

    }

    private StockMarket newMarket(boolean virtualThreads, Stock... stocks) {

        executor = StockMarketApp.newExecutor(virtualThreads, 2);

        return new StockMarket(List.of(stocks), executor, 0);

    }

}
