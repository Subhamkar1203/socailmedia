package com.socialmedia.exception;

public class FriendshipNotFoundException extends RuntimeException {
    public FriendshipNotFoundException() {
        super("No friendship exists between these users.");
    }
}
