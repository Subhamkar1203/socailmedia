package com.socialmedia.exception;

public class FriendRequestNotFoundException extends RuntimeException {
    public FriendRequestNotFoundException(Integer id) {
        super("Friend request not found with ID: " + id);
    }
}
