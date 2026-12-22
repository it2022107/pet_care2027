package com.example.pet_care.core.service.dto.response;

import com.example.pet_care.core.model.VetVerificationStatus;

//A vet's own account, returned to the controllers after registration.
//Not for owners who are choosing a vet: they must not see the vet's email.
//verificationStatus lets the page show the "wait for verification" message (spec 2.4).
public record VetAccountDTO(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        boolean hasProfilePhoto,
        VetVerificationStatus verificationStatus
) {
}
