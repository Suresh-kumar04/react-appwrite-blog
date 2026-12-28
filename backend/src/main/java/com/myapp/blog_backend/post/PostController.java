package com.myapp.blog_backend.post;

import com.myapp.blog_backend.common.InvalidImageException;
import com.myapp.blog_backend.post.dto.CreatePostRequest;
import com.myapp.blog_backend.post.dto.PostResponse;
import com.myapp.blog_backend.post.dto.UpdatePostRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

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

    @GetMapping
    //wraps page as json
    public PagedModel<PostResponse> getAll(
            @PageableDefault(size = 10,sort = "createdAt",direction = Sort.Direction.DESC)
            Pageable pageable){//mvc sees pageable-> pases pageRequest obj using PageableHandlerMethodArgumentResolver
    // It creates a PageRequest from HTTP query parameters or the defaults above.
        return new PagedModel<>(postService.getAll(pageable));
    }

    @GetMapping("/{slug}")
    public PostResponse getBySlug(@PathVariable String slug){
        return postService.getBySlug(slug);
    }

    @PutMapping("/{postId}")
    public PostResponse update(@PathVariable Long postId,
                               @Valid @RequestBody UpdatePostRequest request,
                               @AuthenticationPrincipal UserDetails principal){
        return postService.update(postId,request,principal.getUsername());
    }

    @PutMapping(value = "/{postId}/image",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PostResponse updateImage(@PathVariable Long postId,
                                    @RequestParam("file") List<MultipartFile> files,
                                    @AuthenticationPrincipal UserDetails principal){
        if (files.size() != 1) {
            throw new InvalidImageException("Send exactly one image");
        }
        return postService.updateImage(postId,files.get(0),principal.getUsername());
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long postId,
                        @AuthenticationPrincipal UserDetails principal){
        boolean isAdmin = false;
        for (GrantedAuthority authority : principal.getAuthorities()){
            if (authority.getAuthority().equals("ROLE_ADMIN")){
                isAdmin = true;
                break;
            }
        }
        postService.delete(postId,principal.getUsername(),isAdmin);
    }

}
