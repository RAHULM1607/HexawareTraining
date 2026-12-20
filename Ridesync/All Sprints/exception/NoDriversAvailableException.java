
package com.example.exception;

public class NoDriversAvailableException extends RuntimeException {

    public NoDriversAvailableException(String message) {
        super(message);
    }

    public NoDriversAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
