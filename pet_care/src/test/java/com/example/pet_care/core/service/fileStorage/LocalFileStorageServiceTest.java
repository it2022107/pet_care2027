package com.example.pet_care.core.service.fileStorage;

import com.example.pet_care.core.service.TestFiles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalFileStorageServiceTest {

    private static final String KEY = "pet-photos/15/a.png";

    //JUnit creates this folder for each test and deletes it afterwards
    @TempDir
    private Path tempDir;

    private LocalFileStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new LocalFileStorageService(tempDir.resolve("uploads").toString());
    }

    @Test
    void storedFileCanBeLoadedAndDeleted() throws IOException {
        storage.store(TestFiles.png(), KEY);

        assertThat(storage.exists(KEY)).isTrue();
        assertThat(storage.load(KEY).getContentAsByteArray()).isEqualTo(TestFiles.png().getBytes());

        storage.delete(KEY);
        assertThat(storage.exists(KEY)).isFalse();
    }

    @Test
    void load_rejectsMissingFile() {
        assertThatThrownBy(() -> storage.load(KEY)).isInstanceOf(StorageException.class);
    }

    @Test
    void delete_ignoresMissingFile() {
        assertThatCode(() -> storage.delete(KEY)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"../outside.png", "a/../../outside.png", "/etc/passwd", "", "."})
    void store_rejectsKeysOutsideTheStorageFolder(String key) {
        assertThatThrownBy(() -> storage.store(TestFiles.png(), key)).isInstanceOf(StorageException.class);
    }
}
