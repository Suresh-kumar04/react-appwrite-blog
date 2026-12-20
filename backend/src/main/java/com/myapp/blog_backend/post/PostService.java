package com.myapp.blog_backend.post;

import com.github.slugify.Slugify;
import com.myapp.blog_backend.common.HtmlSanitizer;
import com.myapp.blog_backend.common.InvalidPostException;
import com.myapp.blog_backend.post.dto.CreatePostRequest;
import com.myapp.blog_backend.post.dto.PostResponse;
import com.myapp.blog_backend.user.User;
import com.myapp.blog_backend.user.UserRepository;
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

}
