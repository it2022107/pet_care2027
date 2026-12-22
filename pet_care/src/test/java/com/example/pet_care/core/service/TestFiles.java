package com.example.pet_care.core.service;

import org.springframework.mock.web.MockMultipartFile;

//Small uploaded files for the tests. Only the first bytes matter (see FileTypes).
public final class TestFiles {

    private TestFiles() {
    }

    public static MockMultipartFile jpg() {
        return file(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3, 4, 5});
    }

    public static MockMultipartFile png() {
        return file(new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1});
    }

    public static MockMultipartFile pdf() {
        return file("%PDF-1.7 test".getBytes());
    }

    public static MockMultipartFile empty() {
        return file(new byte[0]);
    }

    //Says it is a jpg, but its content is not
    public static MockMultipartFile fakeJpg() {
        return new MockMultipartFile("file", "cat.jpg", "image/jpeg", "MZ not an image".getBytes());
    }

    private static MockMultipartFile file(byte[] content) {
        return new MockMultipartFile("file", content);
    }
}
