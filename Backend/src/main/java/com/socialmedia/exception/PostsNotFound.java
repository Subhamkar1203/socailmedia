package com.socialmedia.exception;

public class PostsNotFound extends RuntimeException{
    public PostsNotFound(String s)
    {
        super(s);
    }
}
