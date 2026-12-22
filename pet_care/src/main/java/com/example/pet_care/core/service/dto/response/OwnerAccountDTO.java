package com.example.pet_care.core.service.dto.response;

//An owner's own account, returned to the controllers after registration.
//Never contains the password hash or the path of the photo.
public record OwnerAccountDTO(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        boolean hasProfilePhoto
) {
}
