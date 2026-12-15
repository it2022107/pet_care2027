package com.example.pet_care.core.service.fileStorage;

//Thrown when a file cannot be stored, loaded or deleted.
//Unchecked, so that @Transactional rolls back the database changes when it is thrown.
public class StorageException extends RuntimeException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
