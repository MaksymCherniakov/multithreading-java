package org.example.multithreading;

public interface ItemStorage {

    void addItem();
    void removeItem();

    int getItemsNumber();

    boolean isFull();
    boolean isEmpty();

}
