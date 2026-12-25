package com.myapp.blog_backend.auth;

import com.myapp.blog_backend.auth.dto.*;
import com.myapp.blog_backend.common.EmailAlreadyExistException;
import com.myapp.blog_backend.common.InvalidRefreshTokenException;
import com.myapp.blog_backend.security.JwtService;
import com.myapp.blog_backend.user.User;
import com.myapp.blog_backend.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;

    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       RefreshTokenService refreshTokenService,
                       UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
    }


    @Transactional
    public UserResponse register(RegisterRequest request ){
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistException();
        }
        String password = passwordEncoder.encode(request.password());
        User user = new User(request.name(),email,password);

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }

    @Transactional
    public AuthResult login(LoginRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                email,
                request.password()
        ));
        UserDetails pricipal =  (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(pricipal);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        AuthResponse response = AuthResponse.of(token,UserResponse.from(user));
        return AuthResult.of(response,refreshTokenService.issue(user));
    }

    @Transactional
    public AuthResult refresh(String raw){
        User user = refreshTokenService.destroy(raw);
        String accessToken = jwtService.generateToken(
                userDetailsService.loadUserByUsername(user.getEmail())
        );
        AuthResponse response = AuthResponse.of(accessToken,UserResponse.from(user));
        return new AuthResult(response,refreshTokenService.issue(user));
    }






















}