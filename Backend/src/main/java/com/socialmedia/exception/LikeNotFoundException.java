package com.socialmedia.exception;

/**
 * Thrown when a like record cannot be found.
 */
public class LikeNotFoundException extends RuntimeException {

    /**
     * Creates the exception with a custom message.
     *
     * @param message error message
     */
    public LikeNotFoundException(String message) {
        super(message);
    }
}
