package com.myapp.blog_backend.auth;

import com.myapp.blog_backend.auth.dto.AuthResponse;
import com.myapp.blog_backend.auth.dto.LoginRequest;
import com.myapp.blog_backend.auth.dto.RegisterRequest;
import com.myapp.blog_backend.auth.dto.UserResponse;
import com.myapp.blog_backend.common.EmailAlreadyExistException;
import com.myapp.blog_backend.security.JwtService;
import com.myapp.blog_backend.user.User;
import com.myapp.blog_backend.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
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

    @Autowired
    public AuthService(UserRepository userRepository , PasswordEncoder passwordEncoder
                       , AuthenticationManager authenticationManager,
                       JwtService jwtService){
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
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

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                email,
                request.password()
        ));
        UserDetails pricipal =  (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(pricipal);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return AuthResponse.of(token,UserResponse.from(user));
    }
}