package com.socialmedia.exception;

public class FriendRequestAlreadyExistsException extends RuntimeException {
    public FriendRequestAlreadyExistsException() {
        super("A friend request already exists between these users.");
    }
}
