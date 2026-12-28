package com.myapp.blog_backend.post;

import com.github.slugify.Slugify;
import com.myapp.blog_backend.common.*;
import com.myapp.blog_backend.post.dto.CreatePostRequest;
import com.myapp.blog_backend.post.dto.PostResponse;
import com.myapp.blog_backend.post.dto.UpdatePostRequest;
import com.myapp.blog_backend.storage.ImageValidator;
import com.myapp.blog_backend.storage.StorageService;
import com.myapp.blog_backend.storage.dto.StoredImage;
import com.myapp.blog_backend.user.User;
import com.myapp.blog_backend.user.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class PostService {
    private static final Logger log = LoggerFactory.getLogger(PostService.class);
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final HtmlSanitizer sanitizer;
    private static final Slugify SLUGIFY = Slugify.builder().build();
    private final ImageValidator imageValidator;
    private final StorageService storageService;
    private final TransactionTemplate transactionTemplate;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       HtmlSanitizer sanitizer,
                       ImageValidator imageValidator,
                       StorageService storageService,
                       TransactionTemplate transactionTemplate) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.sanitizer = sanitizer;
        this.imageValidator = imageValidator;
        this.storageService = storageService;
        this.transactionTemplate = transactionTemplate;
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
        Post post = new Post(author ,title, uniqueSlugGenerator(title),content,status);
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

    public PostResponse updateImage(Long postId, MultipartFile file,String email){
        imageValidator.validate(file);
        // TransactionTemplate opens a transaction only for this code block, not for Cloudinary.
        // Since author is lazily loaded, accessing post.getAuthor().getEmail()
        // requires an open persistence context. Hence, use a transaction for this read.
        transactionTemplate.execute(tc -> isPostAuthor(postId,email));
        StoredImage newImage = storageService.upload(file);
        String[] oldId = new String[1];//lamda cant change local variable

        PostResponse response = transactionTemplate.execute(tc ->{
            Post oldPost = isPostAuthor(postId,email);
            oldId[0] = oldPost.getImagePublicId();
            oldPost.changeImage(newImage.publicId(),newImage.url());
            postRepository.flush();
            return PostResponse.from(oldPost);
        });

        if (oldId[0] != null){
            try {
                storageService.delete(oldId[0]);
            } catch (StorageException e) {
                log.warn("Could not delete old image {}", oldId[0], e);
            }
        }
        return response;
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
                request.status()
        );
        postRepository.flush();//to update updatedAt field
        return PostResponse.from(post);
    }

    public void delete(Long postId, String email, boolean isAdmin) {
        // 1. delete the post in a transaction, and remember its image
        String imageId = transactionTemplate.execute(tx -> {
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new PostNotFoundException("Post not found " + postId));
            if (!isAdmin && !post.getAuthor().getEmail().equals(email)) {
                throw new PostAccessDeniedException("You're not allowed to delete this post!");
            }
            postRepository.delete(post);
            return post.getImagePublicId();
        });
        // 2. the delete is committed, so now remove the image from cloudnary
        deleteImage(imageId);
    }

    private Post isPostAuthor(Long postId,String email){
        Post post = postRepository.findById(postId).
                orElseThrow(()->new PostNotFoundException("Post Not Found "+ postId));
        if (!post.getAuthor().getEmail().equals(email)){
            throw new PostAccessDeniedException("You're not author of this post!");
        }
        return post;
    }

    public void deleteImage(String publicId){
        if (publicId == null) {
            return;//the post had no image
        }
        try {
            storageService.delete(publicId);
        } catch (StorageException e) {
            log.warn("Could not delete image {}", publicId, e);
        }
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getMine(String email,Pageable pageable){
        return postRepository.findByAuthorEmail(email,pageable)
                .map(PostResponse::from);
    }

    @Transactional(readOnly = true)
    public PostResponse getMineById(Long postId, String email){
        return PostResponse.from(isPostAuthor(postId,email));
    }

}
