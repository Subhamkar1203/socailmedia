package com.socialmedia.exception;

public class FriendRequestNotPendingException extends RuntimeException {
    public FriendRequestNotPendingException() {
        super("This friend request is not in a pending state.");
    }
}
