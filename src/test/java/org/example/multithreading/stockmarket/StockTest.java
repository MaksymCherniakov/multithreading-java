package org.example.multithreading.stockmarket;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockTest {

    @Test
    void givenStock_whenBuy_thenPriceRisesAndSharesDecrease() {

        Stock stock = new Stock("AAA", 100, 1000);

        Optional<Stock.PriceChange> change = stock.buy(10, Double.MAX_VALUE);

        assertTrue(change.isPresent());
        assertEquals(100, change.get().oldPrice(), 1e-9);
        assertTrue(stock.getPrice() > 100);
        assertEquals(990, stock.getAvailableShares());

    }

    @Test
    void givenStock_whenSell_thenPriceFallsAndSharesIncrease() {

        Stock stock = new Stock("AAA", 100, 1000);

        stock.sell(10);

        assertTrue(stock.getPrice() < 100);
        assertEquals(1010, stock.getAvailableShares());

    }

    @Test
    void givenNotEnoughShares_whenBuy_thenRejected() {

        Stock stock = new Stock("AAA", 100, 5);

        assertTrue(stock.buy(6, Double.MAX_VALUE).isEmpty());
        assertEquals(100, stock.getPrice(), 1e-9);
        assertEquals(5, stock.getAvailableShares());

    }

    @Test
    void givenCostAboveLimit_whenBuy_thenRejected() {

        Stock stock = new Stock("AAA", 100, 1000);

        assertTrue(stock.buy(10, 999).isEmpty());
        assertEquals(1000, stock.getAvailableShares());

    }

    @Test
    void givenStock_whenStrongShock_thenPriceNotBelowMinimum() {

        Stock stock = new Stock("AAA", 2, 1000);

        stock.applyShock(0.1);

        assertEquals(Stock.MIN_PRICE, stock.getPrice(), 1e-9);

    }

}
