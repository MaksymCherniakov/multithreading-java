package org.example.multithreading;

public class Storage implements ItemStorage {

    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 100;

    private int itemsNumber;

    @Override
    public synchronized void add() {

        while (itemsNumber == MAX_VALUE) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        itemsNumber++;
        notifyAll();

    }

    @Override
    public synchronized void remove() {

        while (itemsNumber == MIN_VALUE) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        itemsNumber--;
        notifyAll();

    }

    @Override
    public synchronized int getItemsNumber() {
        return itemsNumber;
    }

}
