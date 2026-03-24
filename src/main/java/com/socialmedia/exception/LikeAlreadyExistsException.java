package com.socialmedia.exception;

/**
 * Thrown when a user tries to like a post they already liked.
 */
public class LikeAlreadyExistsException extends RuntimeException {

    /**
     * Creates the exception with a custom message.
     *
     * @param message error message
     */
    public LikeAlreadyExistsException(String message) {
        super(message);
    }
}
