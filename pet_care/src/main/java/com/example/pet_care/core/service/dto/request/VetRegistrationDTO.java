package com.example.pet_care.core.service.dto.request;

import com.example.pet_care.core.model.Species;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

//Same fields as OwnerRegistrationDTO, plus what a vet selects at sign up (spec 2.3).
//Password is not encrypted here. It gets encrypted at service layer.
//The identification documents (ID card, license, degree) and the profile photo are NOT in this dto.
//The controller passes them to the service as separate MultipartFile parameters.
@Getter
@Setter
public class VetRegistrationDTO {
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

    //The species the vet examines. At least 1, up to all of them.
    @NotEmpty
    private Set<Species> species = new HashSet<>();

    //Ids of the ServiceType rows the vet offers. At least 1, up to all of them.
    //Ids and not ServiceType objects, because the form only sends the selected ids.
    //The service loads the ServiceType entities with ServiceTypeRepository.findAllById().
    @NotEmpty
    private Set<Long> serviceTypeIds = new HashSet<>();
}
