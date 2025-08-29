package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MinioDocumentStorageService implements DocumentStorageService {

    private final MinioClient minioClient;

    @Value("${storage.minio.bucket}")
    private String bucketName;

    public MinioDocumentStorageService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Override
    public String save(MultipartFile file, String path) {
        try {
            System.out.println("Upload dans bucket: " + bucketName + " avec object: " + path);

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(path)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            return path; // clé de l’objet dans MinIO
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l’upload MinIO", e);
        }
    }

    @Override
    public void delete(String path) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(path)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Erreur suppression fichier MinIO", e);
        }
    }

    // ✅ Récupérer un fichier comme Resource
    public Resource getFileAsResource(String path) {
        try {
            return new InputStreamResource(
                    minioClient.getObject(
                            GetObjectArgs.builder()
                                    .bucket(bucketName)
                                    .object(path)
                                    .build()
                    )
            );
        } catch (Exception e) {
            throw new RuntimeException("Erreur récupération fichier MinIO", e);
        }
    }
}
