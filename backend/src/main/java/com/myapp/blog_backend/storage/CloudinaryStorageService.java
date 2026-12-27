package com.myapp.blog_backend.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.myapp.blog_backend.common.StorageException;
import com.myapp.blog_backend.storage.dto.StoredImage;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryStorageService implements StorageService {

    private final Cloudinary cloudinary;

    public CloudinaryStorageService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public StoredImage upload(MultipartFile file) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "blog/posts",
                            "resource_type", "image",
                            "allowed_formats", "jpg,png,webp"
                            )
            );
            return new StoredImage((String) result.get("public_id"),//need for delete
                    (String) result.get("secure_url"));
        } catch (IOException | RuntimeException e) {
            throw new StorageException("Image upload failed",e);
        }
    }

    @Override
    public void delete(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId,
                    ObjectUtils.asMap("invalidate", true));
        } catch (IOException | RuntimeException e) {
            throw new StorageException("Image delete failed",e);
        }
    }
}
