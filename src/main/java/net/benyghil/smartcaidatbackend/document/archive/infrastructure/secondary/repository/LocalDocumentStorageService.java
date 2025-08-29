package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;

import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class LocalDocumentStorageService implements DocumentStorageService {

//    @Value("${storage.local.base-path}")  // ✅ corrige le chemin
//    private String basePath;
//
//    @Override
//    public String save(MultipartFile file, String path) throws IOException {
//        Path destination = Paths.get(basePath, path);
//        Files.createDirectories(destination.getParent());
//        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
//        return destination.toString();
//    }
//
//    @Override
//    public void delete(String path) {
//        try {
//            Files.deleteIfExists(Paths.get(path));
//        } catch (IOException e) {
//            throw new RuntimeException("Erreur suppression fichier local", e);
//        }
//    }

    private final Path basePath;

    public LocalDocumentStorageService(@Value("${storage.local.base-path}") String basePath) {
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.basePath);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer le répertoire local: " + this.basePath, e);
        }
    }

    @Override
    public String save(MultipartFile file, String relativePath) throws IOException {
        Path destination = basePath.resolve(relativePath).normalize();
        Files.createDirectories(destination.getParent());
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        // ⚠️ نرجع relativePath فقط
        return relativePath;
    }

    @Override
    public void delete(String relativePath) {
        try {
            Path target = basePath.resolve(relativePath).normalize();
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new RuntimeException("Erreur suppression fichier local", e);
        }
    }

    public Resource getFileAsResource(String relativePath) {
        try {
            Path filePath = basePath.resolve(relativePath).normalize();
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException e) {
            throw new RuntimeException("Erreur récupération fichier local", e);
        }
    }






}
