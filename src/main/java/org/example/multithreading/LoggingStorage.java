package org.example.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Decorator that logs thread activity outside of the Storage lock,
 * so Storage itself only manages thread-safe state.
 * The item count in the log is a snapshot taken after the operation finished.
 */
public class LoggingStorage implements ItemStorage {

    private static final Logger log = LoggerFactory.getLogger(LoggingStorage.class);

    private final ItemStorage delegate;

    public LoggingStorage(ItemStorage delegate) {
        this.delegate = delegate;
    }

    @Override
    public void addItem() throws InterruptedException {
        log.info("add requested");
        delegate.addItem();
        log.info("added, items ~ {}{}", delegate.getItemsNumber(), state());
    }

    @Override
    public void removeItem() throws InterruptedException {
        log.info("remove requested");
        delegate.removeItem();
        log.info("removed, items ~ {}{}", delegate.getItemsNumber(), state());
    }

    @Override
    public int getItemsNumber() {
        return delegate.getItemsNumber();
    }

    @Override
    public boolean isFull() {
        return delegate.isFull();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    private String state() {
        if (delegate.isFull()) {
            return " (full)";
        }
        if (delegate.isEmpty()) {
            return " (empty)";
        }
        return "";
    }

}
