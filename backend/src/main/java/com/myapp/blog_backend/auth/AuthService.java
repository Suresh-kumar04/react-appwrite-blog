package com.myapp.blog_backend.auth;

import com.myapp.blog_backend.auth.dto.RegisterRequest;
import com.myapp.blog_backend.auth.dto.UserResponse;
import com.myapp.blog_backend.common.EmailAlreadyExist;
import com.myapp.blog_backend.user.User;
import com.myapp.blog_backend.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserRepository userRepository , PasswordEncoder passwordEncoder){
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }
    @Transactional
    public UserResponse register(RegisterRequest request ){
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExist();
        }
        String password = passwordEncoder.encode(request.password());
        User user = new User(request.name(),email,password);

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }
}