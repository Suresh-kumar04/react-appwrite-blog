package com.myapp.blog_backend.auth;

import com.myapp.blog_backend.auth.dto.*;
import com.myapp.blog_backend.common.InvalidRefreshTokenException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final boolean cookieSecure;
    private final Duration refreshLifetime;

    @Autowired
    public AuthController(AuthService authService,
                          RefreshTokenService refreshTokenService,
                          @Value("${app.auth.cookie-secure:false}") boolean cookieSecure,
                          @Value("${app.auth.refresh-lifetime:8d}") Duration refreshLifetime) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
        this.cookieSecure = cookieSecure;
        this.refreshLifetime = refreshLifetime;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        return withCookie(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name ="refresh_token" ,required = false) String token
    ){
        if (token == null) throw new InvalidRefreshTokenException();
        return withCookie(authService.refresh(token));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            //extract cookie detail from http
            @CookieValue(name ="refresh_token",required = false) String token
    ){
        if(token!=null) refreshTokenService.revoke(token);
        return ResponseEntity
                .noContent()
                .header(HttpHeaders.SET_COOKIE,cookie("",Duration.ZERO).toString())
                .build();
    }
            //Spring HTTP class that helps construct an HTTP cookie with attributes.
    private ResponseCookie cookie(String refreshToken,Duration refreshLifetime){
        return ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(refreshLifetime)
                .build();

    }
    private ResponseEntity<AuthResponse> withCookie(AuthResult result){
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,//prefix to tell browser to store cookie
                        cookie(result.refreshToken(),refreshLifetime).toString())
                .body(result.authResponse());//not send cookie in body
    }
}



