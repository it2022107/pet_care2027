package com.example.pet_care.core.service.fileStorage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public class S3FileStorageService implements FileStorageService {

    @Override
    public void store(MultipartFile file, String key) {
        throw new UnsupportedOperationException("S3 storage is not implemented yet");
    }

    @Override
    public Resource load(String key) {
        throw new UnsupportedOperationException("S3 storage is not implemented yet");
    }

    @Override
    public void delete(String key) {
        throw new UnsupportedOperationException("S3 storage is not implemented yet");
    }

    @Override
    public boolean exists(String key) {
        throw new UnsupportedOperationException("S3 storage is not implemented yet");
    }
}
