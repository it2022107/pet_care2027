package com.example.pet_care.core.service.dto.request;

import com.example.pet_care.core.model.Sex;
import com.example.pet_care.core.model.Species;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@NoArgsConstructor
public class PetRegistrationDTO {

    @NotNull
    @Enumerated(EnumType.STRING)
    private Species species;

    @NotNull
    @NotBlank
    private String name;


    @Enumerated(EnumType.STRING)
    @NotNull
    private Sex sex;

    @Setter
    @Past
    private LocalDate birthdate;

    //private String photoPath; Need to add it on the constructor of the model class Pet
    //As of now the class does not initialize photoPath




}
