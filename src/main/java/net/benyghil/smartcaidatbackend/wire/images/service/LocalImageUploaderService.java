package net.benyghil.smartcaidatbackend.infrastructure.storage;

import net.benyghil.smartcaidatbackend.wire.images.service.ImageUploaderService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class LocalImageUploaderService implements ImageUploaderService {

    private static final String UPLOAD_ROOT = "C:/smartcaidat-uploads";
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    @Override
    public String upload(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Fichier vide ou nul.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("Fichier sans extension.");
        }

        String extension = getExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Extension non autorisée : " + extension);
        }

        String safeFilename = UUID.randomUUID() + "_" + originalFilename.replaceAll("[^a-zA-Z0-9.\\-]", "_");
        String fullFolderPath = UPLOAD_ROOT + "/" + folder;
        File folderDir = new File(fullFolderPath);
        if (!folderDir.exists()) {
            boolean created = folderDir.mkdirs();
            if (!created) {
                throw new RuntimeException("Impossible de créer le dossier de destination.");
            }
        }

        File dest = new File(folderDir, safeFilename);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("Échec de l’enregistrement du fichier", e);
        }

        // Exemple : /uploads/citizens/fichier.jpg
        return "/uploads/" + folder + "/" + safeFilename;
    }

    private String getExtension(String filename) {
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
