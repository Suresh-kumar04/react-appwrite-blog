package com.myapp.blog_backend.auth.dto;

public record AuthResult(AuthResponse authResponse ,String refreshToken) {
    public static AuthResult of(AuthResponse response , String refreshToken){
        return new AuthResult(
                response,
                refreshToken
        );
    }
}
