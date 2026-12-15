package com.example.pet_care.core.service.fileStorage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

//Stores files in a folder on this computer: key "vet-documents/42/license-....pdf"
//is saved as {root-dir}/vet-documents/42/license-....pdf
//
//Used when petcare.storage.type is "local" (or not set) in application.yml.
//For development and the demo. In production with several servers, use S3FileStorageService.
@Service
@ConditionalOnProperty(name = "petcare.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    //Absolute, normalized path of the folder that holds every stored file.
    private final Path rootDir;

    public LocalFileStorageService(@Value("${petcare.storage.local.root-dir:./uploads}") String rootDir) {
        this.rootDir = Path.of(rootDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException e) {
            throw new StorageException("Could not create the storage folder " + this.rootDir, e);
        }
    }

    @Override
    public void store(MultipartFile file, String key) {
        Path target = resolve(key);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(target.getParent());   // e.g. creates vet-documents/42/
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Could not store file " + key, e);
        }
    }

    @Override
    public Resource load(String key) {
        Path path = resolve(key);
        if (!Files.isRegularFile(path)) {
            throw new StorageException("File not found: " + key);
        }
        return new FileSystemResource(path);
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));   // no error if the file is already gone
        } catch (IOException e) {
            throw new StorageException("Could not delete file " + key, e);
        }
    }

    @Override
    public boolean exists(String key) {
        return Files.isRegularFile(resolve(key));
    }

    //Turns a key into a path inside rootDir.
    //Refuses keys that would point outside it (e.g. "../../etc/passwd" or "/etc/passwd").
    //Keys from StorageKeys are always safe; this protects against a key built some other way.
    private Path resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new StorageException("Empty storage key");
        }
        Path path = rootDir.resolve(key).normalize();
        if (!path.startsWith(rootDir) || path.equals(rootDir)) {
            throw new StorageException("Invalid storage key: " + key);
        }
        return path;
    }
}
