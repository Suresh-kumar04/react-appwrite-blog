package com.myapp.blog_backend.auth.dto;

import com.myapp.blog_backend.user.User;

public record UserResponse(Long id , String name , String email) {
    public static UserResponse from(User user){
        return new UserResponse(user.getId(),user.getName(),user.getEmail());
    }
}
