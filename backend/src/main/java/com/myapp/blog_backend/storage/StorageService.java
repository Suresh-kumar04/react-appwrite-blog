package com.myapp.blog_backend.storage;

import com.myapp.blog_backend.storage.dto.StoredImage;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    StoredImage upload(MultipartFile file);
    void delete(String publicId);
}

