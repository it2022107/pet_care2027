package com.example.pet_care.core.service.fileStorage;

import com.example.pet_care.core.model.VetDocumentType;

import java.util.UUID;

//The one place that decides the key (path) of every stored file.
//
//  vet-documents/{vetId}/{type}-{uuid}.{ext}   e.g. vet-documents/42/license-3f9c...e1.pdf
//  profile-photos/{userId}/{uuid}.{ext}        e.g. profile-photos/42/a71b...07.jpg
//  pet-photos/{petId}/{uuid}.{ext}             e.g. pet-photos/15/c2d4...9a.png
//
//Rules:
//- The name the user uploaded is never used: a random UUID makes keys impossible to guess
//  and harmless (no "../" tricks, no strange characters, no two files with the same name).
//- The extension comes from the checked file type (pdf, jpg, png), not from the uploaded name.
//- The id comes first, so all files of one vet/user/pet are in one folder and can be deleted together.
//  The id exists only after save(), so save the entity first, then store the file.
//- userId is AppUser's id. Owner, Vet and Admin share that id sequence, so it is unique across roles.
public final class StorageKeys {

    private StorageKeys() {
    }

    public static String vetDocument(Long vetId, VetDocumentType type, String extension) {
        return "vet-documents/" + vetId + "/" + type.name().toLowerCase() + "-" + UUID.randomUUID() + "." + extension;
    }

    public static String profilePhoto(Long userId, String extension) {
        return "profile-photos/" + userId + "/" + UUID.randomUUID() + "." + extension;
    }

    //Pet has no photo field yet (spec 3.1 allows an optional photo).
    public static String petPhoto(Long petId, String extension) {
        return "pet-photos/" + petId + "/" + UUID.randomUUID() + "." + extension;
    }
}
