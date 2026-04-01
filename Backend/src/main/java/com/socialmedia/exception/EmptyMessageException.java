package com.socialmedia.exception;

public class EmptyMessageException extends RuntimeException {
    public EmptyMessageException() {
        super("Message text cannot be empty.");
    }
}
