package com.myapp.blog_backend.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post,Long> {
    boolean existsBySlug(String slug);
    // Overrides the default LAZY fetching strategy for this query.
    // Fetches Post along with its associated Author.
    @EntityGraph(attributePaths = "author")
    Page<Post> findByStatus(PostStatus status ,Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Optional<Post> findBySlugAndStatus(String slug ,PostStatus status);

    @EntityGraph(attributePaths = "author")
    Page<Post> findByAuthorEmail(String email, Pageable pageable);//for fetching inactive posts




















}
