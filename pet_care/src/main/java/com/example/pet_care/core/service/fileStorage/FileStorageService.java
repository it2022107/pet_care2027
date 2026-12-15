package com.example.pet_care.core.service.fileStorage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

//Stores uploaded files (vet documents, profile photos, pet photos) outside the database.
//The database only keeps the key of each file (e.g. VetDocument.filepath).
//
//The services decide WHAT the key is (see StorageKeys). The implementation decides WHERE it goes:
//  LocalFileStorageService (development): key -> {petcare.storage.local.root-dir}/{key}
//  S3FileStorageService (production):     key -> object key in {petcare.storage.s3.bucket}
//Which implementation is used is chosen with petcare.storage.type in application.yml.
//
//Files are never public. They are only served through a controller that checks who is asking.
//
//No @Service here: Spring creates beans from classes, not interfaces.
//The annotation goes on the implementation that should be used.
public interface FileStorageService {

    //Saves the file under the given key. Overwrites a file with the same key.
    //Throws StorageException if the file cannot be saved.
    void store(MultipartFile file, String key);

    //Returns the file, to be streamed to the user by a controller.
    //Throws StorageException if there is no file with this key.
    Resource load(String key);

    //Deletes the file. Does nothing if there is no file with this key,
    //so it is safe to call when cleaning up after a failed registration.
    void delete(String key);

    boolean exists(String key);
}
