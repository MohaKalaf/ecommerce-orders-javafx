package com.mohammadkalaf.exceptions;

// Custom exception to handle business logic failures during the checkout process.
// This allows the frontend to catch this specific error and display a user-friendly UI alert.
public class InsufficientStockException extends Exception {

    public InsufficientStockException(String message) {
        super(message);
    }
}