package com.example.pet_care.core.service.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

//Say a vet registers to our service.
//The controller methods will create a DTO, then the dto is transformed to a real entity
//in the service layer
//Password in dtos is not encrypted. It gets encrypted at service layer.

@Getter
@Setter
public class OwnerRegistrationDTO {
    @NotBlank @Size(max = 20)
    private String username;

    @NotBlank @Size(min = 8, max = 72)   // 72 = BCrypt limit
    private String password;

    @NotBlank @Email
    @Size(max = 254)
    private String email;

    @NotBlank @Size(max = 20)
    private String phoneNumber;

    @NotBlank @Size(max = 100)
    private String firstName;

    @NotBlank @Size(max = 100)
    private String lastName;

    @NotNull
    @Past
    private LocalDate birthdate;

    @NotBlank
    private String address;

    @NotBlank
    private String postalCode;
}
