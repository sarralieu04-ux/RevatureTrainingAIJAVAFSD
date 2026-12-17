package com.banking.exception;
import java.util.logging.Logger;

public class InvalidAccountException extends Exception {
    private static final Logger LOGGER = Logger.getLogger("com.banking"); //call logger to log whenever this exception is called

    public InvalidAccountException(String message) {
        super(message);
        LOGGER.severe("InvalidAccountException: " + message);
    }

    public InvalidAccountException(String message, Throwable cause) {
        super(message, cause); //2 constructors for with and without cause
        LOGGER.severe("InvalidAccountException: " + message);
    }
}