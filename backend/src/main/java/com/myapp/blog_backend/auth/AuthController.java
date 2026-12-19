package com.myapp.blog_backend.auth;

import com.myapp.blog_backend.auth.dto.AuthResponse;
import com.myapp.blog_backend.auth.dto.LoginRequest;
import com.myapp.blog_backend.auth.dto.RegisterRequest;
import com.myapp.blog_backend.auth.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }
}



