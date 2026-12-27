package com.myapp.blog_backend.storage;

import com.myapp.blog_backend.common.InvalidImageException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Component
public class ImageValidator {

    private static final Set<String> ALLOWED =
            Set.of("image/jpeg", "image/png", "image/webp");

    public void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidImageException("Image file is empty");
        }
        String type = file.getContentType();//Returns MIME type (image/png)
        if (type == null || !ALLOWED.contains(type)) {
            throw new InvalidImageException("Only JPEG, PNG and WebP are allowed");
        }
    }
}