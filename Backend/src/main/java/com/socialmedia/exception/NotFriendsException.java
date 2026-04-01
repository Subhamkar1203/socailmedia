package com.socialmedia.exception;

public class NotFriendsException extends RuntimeException {
    public NotFriendsException() {
        super("These users are not friends yet.");
    }
}
