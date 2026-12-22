package com.example.pet_care.core.service.fileStorage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class StoredFileCleanupTest {

    private static final String KEY = "pet-photos/15/a.png";

    private final FileStorageService fileStorageService = mock(FileStorageService.class);
    private final StoredFileCleanup cleanup = new StoredFileCleanup(fileStorageService);

    @AfterEach
    void tearDown() {
        TransactionSynchronizationManager.clear();
    }

    @Test
    void deletesFileWhenTransactionIsRolledBack() {
        endTransactionWith(TransactionSynchronization.STATUS_ROLLED_BACK);

        verify(fileStorageService).delete(KEY);
    }

    @Test
    void keepsFileWhenTransactionIsCommitted() {
        endTransactionWith(TransactionSynchronization.STATUS_COMMITTED);

        verify(fileStorageService, never()).delete(KEY);
    }

    @Test
    void failsWithoutATransaction() {
        assertThatIllegalStateException().isThrownBy(() -> cleanup.deleteFileIfRolledBack(KEY));
    }

    private void endTransactionWith(int status) {
        TransactionSynchronizationManager.initSynchronization();
        cleanup.deleteFileIfRolledBack(KEY);
        TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCompletion(status));
    }
}
