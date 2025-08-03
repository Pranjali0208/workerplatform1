package com.workerplatform1.uploads;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileUploadService {

    // Define the upload directory inside `static/uploads/`
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    // Ensure the upload directory exists
    public FileUploadService() {
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs(); // Create directory if it doesn't exist
        }
    }

    // Method to upload file and return the stored filename
    public String saveFile(MultipartFile file) {
        if (file.isEmpty()) {
            return null; // No file uploaded
        }

        try {
            // Generate a unique filename
            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR, filename);
            file.transferTo(filePath.toFile());

            // Ensure the file has read permissions
            Files.setPosixFilePermissions(filePath,
                    Files.getPosixFilePermissions(filePath));

            // Print uploaded file path for debugging
            System.out.println("Uploaded File Path: " + filePath.toAbsolutePath());

            return filename; // Return filename to save in the database
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
