package com.socialmedia.exception;

public class AlreadyFriendsException extends RuntimeException {
    public AlreadyFriendsException() {
        super("These users are already friends.");
    }
}
