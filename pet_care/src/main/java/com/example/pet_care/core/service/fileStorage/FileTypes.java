package com.example.pet_care.core.service.fileStorage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

//Finds the real type of an uploaded file by reading its first bytes ("magic bytes").
//The file name and the content type come from the user's browser and can be faked
//(e.g. virus.exe renamed to cat.jpg), so they are never trusted.
//
//  JPG  starts with  FF D8 FF
//  PNG  starts with  89 50 4E 47 0D 0A 1A 0A   (‰PNG\r\n\u001A\n)
//  PDF  starts with  25 50 44 46 2D            (%PDF-)
//
//The returned extension ("jpg", "png", "pdf") is the one StorageKeys puts at the end of the key.
public final class FileTypes {

    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-'};

    //The longest signature above. Only this many bytes are read from the file.
    private static final int HEADER_LENGTH = 8;

    private FileTypes() {
    }

    //For profile photos and pet photos.
    //Returns null if no photo was sent (photos are optional), "jpg" or "png" if valid.
    //Throws IllegalArgumentException for any other file.
    public static String imageExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        byte[] header = readHeader(file);
        if (startsWith(header, JPG)) {
            return "jpg";
        }
        if (startsWith(header, PNG)) {
            return "png";
        }
        throw new IllegalArgumentException("The photo must be a JPG or PNG image");
    }

    //For the vet identification documents (spec 2.3: pdf, jpg and png).
    //Documents are required, so a missing file is an error too.
    //Returns "pdf", "jpg" or "png". Throws IllegalArgumentException otherwise.
    public static String documentExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A required document is missing");
        }
        byte[] header = readHeader(file);
        if (startsWith(header, PDF)) {
            return "pdf";
        }
        if (startsWith(header, JPG)) {
            return "jpg";
        }
        if (startsWith(header, PNG)) {
            return "png";
        }
        throw new IllegalArgumentException("Documents must be PDF, JPG or PNG files");
    }

    //The content type that matches an extension returned above, e.g. for VetDocument.contentType
    //and for the Content-Type header when a controller sends the file back.
    public static String contentType(String extension) {
        return switch (extension) {
            case "pdf" -> "application/pdf";
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            default -> throw new IllegalArgumentException("Unknown extension: " + extension);
        };
    }

    private static byte[] readHeader(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(HEADER_LENGTH);
        } catch (IOException e) {
            throw new StorageException("Could not read the uploaded file", e);
        }
    }

    private static boolean startsWith(byte[] header, byte[] signature) {
        if (header.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (header[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
