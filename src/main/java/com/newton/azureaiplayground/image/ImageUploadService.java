package com.newton.azureaiplayground.image;

import org.springframework.ai.content.Media;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImageUploadService {

    private static final List<String> ALLOWED_MIME_TYPES = List.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    // In app Memory storage for uploaded images
    private final Map<String, byte[]> uploadedImages = new ConcurrentHashMap<>();

    public String uploadImage(MultipartFile file) throws IOException {
        validateFile(file);

        String imageId = UUID.randomUUID().toString();
        byte[] imageData = file.getBytes();

        uploadedImages.put(imageId, imageData);

        return imageId;
    }

    public boolean imageExists(String imageId) {
        return uploadedImages.containsKey(imageId);
    }


    public Media getImageAsMedia(String imageId) {
        if (!uploadedImages.containsKey(imageId)) {
            throw new IllegalArgumentException("Image not found");
        }

        byte[] imageData = uploadedImages.get(imageId);

        return Media.builder()
                .id(imageId)
                .mimeType(MimeTypeUtils.IMAGE_PNG)
                .data(imageData)
                .build();
    }

    public byte[] getImageData(String imageId) {
        if (!uploadedImages.containsKey(imageId)) {
            throw new IllegalArgumentException("Image not found");
        }

        return uploadedImages.get(imageId);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Allowed types: " + ALLOWED_MIME_TYPES);
        }
    }

}
