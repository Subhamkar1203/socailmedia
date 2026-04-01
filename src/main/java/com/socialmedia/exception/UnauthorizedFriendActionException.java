package com.socialmedia.exception;

public class UnauthorizedFriendActionException extends RuntimeException {
    public UnauthorizedFriendActionException(String action) {
        super("Only the receiver can " + action + " this friend request.");
    }
}
