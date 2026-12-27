package com.myapp.blog_backend.post;

import com.myapp.blog_backend.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "posts")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    @JoinColumn(name = "author_id" , nullable = false)
    private User author;

    @Column(nullable = false , length = 200)
    private String title;

    @Column(nullable = false , unique = true )
    private String slug;

    @Column(nullable = false , columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "image_public_id")
    private String imagePublicId;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private PostStatus status;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at" , nullable = false)
    private Instant updatedAt;

    protected Post(){

    }
    public Post(User author, String title, String slug, String content,
                PostStatus status) {
        this.author = author;
        this.title = title;
        this.slug = slug;
        this.content = content;
        this.status = status;
    }

    public void update(String title, String content, PostStatus status) {
        this.title = title;
        this.content = content;
        this.status = status;
    }

    public void changeImage(String imagePublicId, String imageUrl) {
        this.imagePublicId = imagePublicId;
        this.imageUrl = imageUrl;
    }

    public String getContent() {
        return content;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getId() {
        return id;
    }

    public User getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getImagePublicId() {
        return imagePublicId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public PostStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdateAt() {
        return updatedAt;
    }
}
