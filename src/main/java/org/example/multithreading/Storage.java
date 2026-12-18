package org.example.multithreading;

public class Storage {

    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 100;

    private final boolean logThreadActivity;

    private int itemsNumber;

    public Storage() {
        this(false);
    }

    public Storage(boolean logThreadActivity) {
        this.logThreadActivity = logThreadActivity;
    }

    public synchronized void add() {

        while (itemsNumber == MAX_VALUE) {
            try {
                log("WAITING (add, storage full)");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        itemsNumber++;
        log("added   -> items = " + itemsNumber);
        notifyAll();

    }

    public synchronized void remove() {

        while (itemsNumber == MIN_VALUE) {
            try {
                log("WAITING (remove, storage empty)");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        itemsNumber--;
        log("removed -> items = " + itemsNumber);
        notifyAll();

    }

    private void log(String message) {
        if (logThreadActivity) {
            System.out.println(Thread.currentThread().getName() + ": " + message);
        }
    }

    public synchronized int getItemsNumber() {
        return itemsNumber;
    }

}
