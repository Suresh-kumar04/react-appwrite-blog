package com.myapp.blog_backend.post.dto;

import com.myapp.blog_backend.post.PostStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdatePostRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String content,
        String featuredImage,
        @NotNull PostStatus status
        ) {
}
