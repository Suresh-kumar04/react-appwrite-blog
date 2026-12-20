package com.myapp.blog_backend.user;

import com.myapp.blog_backend.auth.dto.UserResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }
    @GetMapping("/me")
                            //object form SecurityContext provided by AuthenticationPrincipalArgumentResolver
    public UserResponse me(@AuthenticationPrincipal UserDetails principal){
        return userService.getByEmail(principal.getUsername());
    }
}
