package com.myapp.blog_backend.storage.dto;

import org.springframework.web.multipart.MultipartFile;

public record StoredImage(String publicId, String url) {}
