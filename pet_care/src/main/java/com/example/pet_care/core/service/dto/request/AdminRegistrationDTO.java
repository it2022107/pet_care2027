package com.example.pet_care.core.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

//An admin only has a username and a password (see Admin and AppUser).
//There is no public sign up for admins: an admin is created by another admin or at startup.
//Password is not encrypted here. It gets encrypted at service layer.
@Getter
@Setter
public class AdminRegistrationDTO {
    @NotBlank @Size(max = 20)
    private String username;

    @NotBlank @Size(min = 8, max = 72)   // 72 = BCrypt limit
    private String password;
}
