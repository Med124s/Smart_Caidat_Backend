package net.benyghil.smartcaidatbackend.wire.images.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImageUploaderService {
    String upload(MultipartFile file, String folder);
}