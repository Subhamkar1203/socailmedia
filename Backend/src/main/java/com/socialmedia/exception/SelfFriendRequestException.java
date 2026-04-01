package com.socialmedia.exception;

public class SelfFriendRequestException extends RuntimeException {
    public SelfFriendRequestException() {
        super("You cannot send a friend request to yourself.");
    }
}
