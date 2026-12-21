package org.example.multithreading;

public interface ItemStorage {

    void addItem() throws InterruptedException;
    void removeItem() throws InterruptedException;

    int getItemsNumber();

    boolean isFull();
    boolean isEmpty();

}
