package com.example.pet_care.core.service.fileStorage;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

//The database can undo its own changes, but not a file that was already stored.
//This deletes the file when the transaction that stored it is rolled back.
@Component
@RequiredArgsConstructor
public class StoredFileCleanup {

    private final FileStorageService fileStorageService;

    //Call right after FileStorageService.store(), inside a @Transactional method.
    //Throws IllegalStateException if there is no active transaction.
    public void deleteFileIfRolledBack(String key) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    fileStorageService.delete(key);
                }
            }
        });
    }
}
