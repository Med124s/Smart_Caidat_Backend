package net.benyghil.smartcaidatbackend.document.request.domain.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class DocumentStorageService {

    private final String uploadDir = "uploads/requests";

    public String storeFile(MultipartFile file, String requestPublicId) throws IOException {
        Path dirPath = Paths.get(uploadDir, requestPublicId);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        String originalFileName = file.getOriginalFilename();
        Path filePath = dirPath.resolve(originalFileName);
        Files.write(filePath, file.getBytes());

        // Retourne path relatif pour sauvegarde dans DB
        return filePath.toString();
    }
}
