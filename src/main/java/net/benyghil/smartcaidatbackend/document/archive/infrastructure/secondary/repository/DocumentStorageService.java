package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface DocumentStorageService {
    String save(MultipartFile file, String path) throws IOException;
    void delete(String path);
}
