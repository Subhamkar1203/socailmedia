package com.socialmedia.exception;

public class MessageTooLongException extends RuntimeException {
    public MessageTooLongException(int maxLength) {
        super("Message text exceeds the maximum allowed length of " + maxLength + " characters.");
    }
}
