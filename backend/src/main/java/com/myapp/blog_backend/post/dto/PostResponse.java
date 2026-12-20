package com.myapp.blog_backend.post.dto;

import com.myapp.blog_backend.post.Post;
import com.myapp.blog_backend.post.PostStatus;

import java.time.Instant;

public record PostResponse(Long id, String title, String slug, String content, String featuredImage,
                           PostStatus status , String authorName , Instant createdAt) {
    public static PostResponse from(Post post){
        return  new PostResponse(
                post.getId(),post.getTitle(),post.getSlug(),post.getContent(),post.getFeaturedImage(),
                post.getStatus(),post.getAuthor().getName(),post.getCreatedAt()
        );
    }
}
