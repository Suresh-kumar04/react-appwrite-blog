package com.myapp.blog_backend.common;

public class EmailAlreadyExistException extends RuntimeException {
    public EmailAlreadyExistException()
    {
        super("Email is already registered.Try logging in");
    }
}
