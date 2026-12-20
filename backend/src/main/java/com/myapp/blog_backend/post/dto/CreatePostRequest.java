package com.myapp.blog_backend.post.dto;

import com.myapp.blog_backend.post.PostStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200,message = "Title must be under 201 characters")
        String title,

        @NotBlank(message = "Content is required")
        String content,

        String featuredImage,
        PostStatus status
) {
}
