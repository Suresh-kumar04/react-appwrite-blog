package com.myapp.blog_backend.common;

public class StorageException extends RuntimeException {
    public StorageException(String message,Throwable cause) {
        super(message,cause);
    }
}
