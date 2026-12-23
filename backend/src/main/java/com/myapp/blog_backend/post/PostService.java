package com.myapp.blog_backend.post;

import com.github.slugify.Slugify;
import com.myapp.blog_backend.common.HtmlSanitizer;
import com.myapp.blog_backend.common.InvalidPostException;
import com.myapp.blog_backend.common.PostAccessDeniedException;
import com.myapp.blog_backend.common.PostNotFoundException;
import com.myapp.blog_backend.post.dto.CreatePostRequest;
import com.myapp.blog_backend.post.dto.PostResponse;
import com.myapp.blog_backend.post.dto.UpdatePostRequest;
import com.myapp.blog_backend.user.User;
import com.myapp.blog_backend.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final HtmlSanitizer sanitizer;
    private static final Slugify SLUGIFY = Slugify.builder().build();

    public PostService(PostRepository postRepository, UserRepository userRepository, HtmlSanitizer sanitizer) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.sanitizer = sanitizer;
    }

    @Transactional
    public PostResponse create(String authorEmail , CreatePostRequest request){
        User author = userRepository.findByEmail(authorEmail).
                orElseThrow(()->new UsernameNotFoundException("User not found"));
        String title = request.title().trim();
        String content = sanitizer.sanitize(request.content());
        if(content.isBlank()){
            throw new InvalidPostException("Content is required");
        }
        PostStatus status = request.status() !=null?request.status() : PostStatus.ACTIVE;
        Post post = new Post(author ,title, uniqueSlugGenerator(title),content,request.featuredImage()
        ,status);
        return PostResponse.from(postRepository.save(post));
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getAll(Pageable pageable){
        Page<Post> posts = postRepository.findByStatus(PostStatus.ACTIVE , pageable);
        return posts.map(post -> PostResponse.from(post));
    }

    @Transactional(readOnly = true)
    public PostResponse getBySlug(String slug){
        Post post = postRepository.findBySlugAndStatus(slug,PostStatus.ACTIVE)
                .orElseThrow(() -> new PostNotFoundException("post not found " +slug));
        return PostResponse.from(post);
    }

    private String uniqueSlugGenerator(String title){
        String base = SLUGIFY.slugify(title);
        if (base.isEmpty()){
            base ="new-post";
        }
        int has = 0;
        String slug = base;
        while (postRepository.existsBySlug(slug)){
            has++;
            slug = base+"-"+has;
        }
        return  slug;
    }
    @Transactional
    public PostResponse update(Long postId, UpdatePostRequest request,String email){
        Post post = isPostAuthor(postId,email);
        post.update(
                request.title(),
                sanitizer.sanitize(request.content()),
                request.featuredImage(),
                request.status()
        );
        postRepository.flush();//to update updatedAt field
        return PostResponse.from(post);
    }

    @Transactional
    public void delete(Long postId,String email,boolean isAdmin){
        Post post = postRepository.findById(postId).
                orElseThrow(()->new PostNotFoundException("post not found "+ postId) );
        if (!isAdmin && !post.getAuthor().getEmail().equals(email)){
            throw  new PostAccessDeniedException("You're not allowed to delete this post!");
        }
        postRepository.delete(post);
    }

    private Post isPostAuthor(Long postId,String email){
        Post post = postRepository.findById(postId).
                orElseThrow(()->new PostNotFoundException("Post Not Found "+ postId));
        if (!post.getAuthor().getEmail().equals(email)){
            throw new PostAccessDeniedException("You're not author of this post!");
        }
        return post;
    }

}
