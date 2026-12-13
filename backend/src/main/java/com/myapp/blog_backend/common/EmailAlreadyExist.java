package com.myapp.blog_backend.common;

public class EmailAlreadyExist extends RuntimeException {
    public EmailAlreadyExist()
    {
        super("Email is already registered.Try logging in");
    }
}
