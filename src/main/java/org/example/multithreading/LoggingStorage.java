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
    public void add() {
        log.info("add requested");
        delegate.add();
        log.info("added, items ~ {}", delegate.getItemsNumber());
    }

    @Override
    public void remove() {
        log.info("remove requested");
        delegate.remove();
        log.info("removed, items ~ {}", delegate.getItemsNumber());
    }

    @Override
    public int getItemsNumber() {
        return delegate.getItemsNumber();
    }

}
