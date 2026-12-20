package com.myapp.blog_backend.post;

import com.myapp.blog_backend.post.dto.CreatePostRequest;
import com.myapp.blog_backend.post.dto.PostResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(@AuthenticationPrincipal UserDetails principal,
                               @Valid @RequestBody CreatePostRequest request){
        return postService.create(principal.getUsername(),request);
    }
}
