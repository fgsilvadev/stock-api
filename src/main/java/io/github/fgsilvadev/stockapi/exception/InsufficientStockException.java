package io.github.fgsilvadev.stockapi.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(int available, int amount) {
        super("Insufficient stock: available " + available + ", requested removal of " + Math.abs(amount));
    }
}
