package com.myapp.blog_backend.post;

import com.myapp.blog_backend.post.dto.PostResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/posts")
//for fetching inactive posts
public class MyPostController{
    private final PostService postService;

    public MyPostController(PostService postService) {
        this.postService = postService;
    }
    @GetMapping
    public PagedModel<PostResponse> getMine(
           @AuthenticationPrincipal UserDetails principal,
           @PageableDefault(size = 10 , sort = "createdAt", direction = Sort.Direction.DESC)
           Pageable pageable
    ){
        return new PagedModel<>(postService.getMine(principal.getUsername(),pageable));
    }

    @GetMapping("/{postId}")
    public PostResponse getMineById(@PathVariable Long postId,
                                    @AuthenticationPrincipal UserDetails principal) {
        return postService.getMineById(postId, principal.getUsername());
    }

}