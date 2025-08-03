package com.workerplatform1.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Service
public class ImageService {

    private final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    public String saveImage(MultipartFile image) {
        try {
            if (image == null || image.isEmpty()) {
                System.out.println("❌ Image is empty or null");
                return null;
            }

            String contentType = image.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                System.out.println("❌ Invalid file type: " + contentType);
                return null; // Invalid file type
            }

            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("✅ Image saved successfully: " + fileName);
            return fileName;
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Image upload failed: " + e.getMessage());
            return null;
        }
    }

    public void deleteImage(String fileName) {
        try {
            if (fileName != null) {
                Path path = Paths.get(UPLOAD_DIR + fileName);
                Files.deleteIfExists(path);
                System.out.println("✅ Image deleted: " + fileName);
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Failed to delete image: " + e.getMessage());
        }
    }
}
