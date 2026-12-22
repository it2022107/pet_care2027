package com.example.pet_care.core.service.fileStorage;

import com.example.pet_care.core.service.TestFiles;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class FileTypesTest {

    @Test
    void imageExtension_acceptsJpgAndPng() {
        assertThat(FileTypes.imageExtension(TestFiles.jpg())).isEqualTo("jpg");
        assertThat(FileTypes.imageExtension(TestFiles.png())).isEqualTo("png");
    }

    @Test
    void imageExtension_returnsNullWhenThereIsNoPhoto() {
        assertThat(FileTypes.imageExtension(null)).isNull();
        assertThat(FileTypes.imageExtension(TestFiles.empty())).isNull();
    }

    @Test
    void imageExtension_rejectsOtherFiles() {
        assertThatIllegalArgumentException().isThrownBy(() -> FileTypes.imageExtension(TestFiles.pdf()));
        assertThatIllegalArgumentException().isThrownBy(() -> FileTypes.imageExtension(TestFiles.fakeJpg()));
    }

    @Test
    void documentExtension_acceptsPdfJpgAndPng() {
        assertThat(FileTypes.documentExtension(TestFiles.pdf())).isEqualTo("pdf");
        assertThat(FileTypes.documentExtension(TestFiles.jpg())).isEqualTo("jpg");
        assertThat(FileTypes.documentExtension(TestFiles.png())).isEqualTo("png");
    }

    @Test
    void documentExtension_rejectsMissingAndOtherFiles() {
        assertThatIllegalArgumentException().isThrownBy(() -> FileTypes.documentExtension(null));
        assertThatIllegalArgumentException().isThrownBy(() -> FileTypes.documentExtension(TestFiles.empty()));
        assertThatIllegalArgumentException().isThrownBy(() -> FileTypes.documentExtension(TestFiles.fakeJpg()));
    }
}
