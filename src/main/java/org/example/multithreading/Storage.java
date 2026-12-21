package org.example.multithreading;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Storage implements ItemStorage {

    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 100;

    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    // conditions are bound to the write lock: a read lock does not support them
    private final Condition notFull  = lock.writeLock().newCondition();
    private final Condition notEmpty = lock.writeLock().newCondition();

    private int itemsNumber;

    @Override
    public void addItem() throws InterruptedException {

        lock.writeLock().lockInterruptibly();
        try {
            while (itemsNumber == MAX_VALUE) {
                notFull.await();
            }

            if (itemsNumber >= MAX_VALUE) {
                throw new IllegalStateException("Storage overflow: " + itemsNumber);
            }

            itemsNumber++;
            notEmpty.signal();
        } finally {
            lock.writeLock().unlock();
        }

    }

    @Override
    public void removeItem() throws InterruptedException {

        lock.writeLock().lockInterruptibly();
        try {
            while (itemsNumber == MIN_VALUE) {
                notEmpty.await();
            }

            if (itemsNumber <= MIN_VALUE) {
                throw new IllegalStateException("Storage underflow: " + itemsNumber);
            }

            itemsNumber--;
            notFull.signal();
        } finally {
            lock.writeLock().unlock();
        }

    }

    @Override
    public int getItemsNumber() {

        lock.readLock().lock();
        try {
            return itemsNumber;
        } finally {
            lock.readLock().unlock();
        }

    }

    @Override
    public boolean isFull() {

        lock.readLock().lock();
        try {
            return itemsNumber == MAX_VALUE;
        } finally {
            lock.readLock().unlock();
        }

    }

    @Override
    public boolean isEmpty() {

        lock.readLock().lock();
        try {
            return itemsNumber == MIN_VALUE;
        } finally {
            lock.readLock().unlock();
        }

    }

}
