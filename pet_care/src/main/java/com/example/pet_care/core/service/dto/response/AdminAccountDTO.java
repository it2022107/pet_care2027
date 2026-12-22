package com.example.pet_care.core.service.dto.response;

//An admin's own account, returned to the controllers. Never contains the password hash.
public record AdminAccountDTO(
        Long id,
        String username
) {
}
