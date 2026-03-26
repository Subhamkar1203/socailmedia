package com.socialmedia.exception;

public class GroupNotFoundException extends RuntimeException {

    public GroupNotFoundException(Integer id) {
        super("Group not found with ID: " + id);
    }
}
