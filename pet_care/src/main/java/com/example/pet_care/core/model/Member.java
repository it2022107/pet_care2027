package com.example.pet_care.core.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@MappedSuperclass
@Getter
@Setter //every field here is profile data the member can edit
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Member extends AppUser {
    //Member is not a table. Member is a MappedSuperclass. It means that the fields written here are used for the Vet and Owner tables
    //This tells java that the tables Owner and Vet get the fields mentioned in this class.
    //Instead of writing the same fields for owner and vet twice, I write them here.
    //Easier to change them later.
    //Email is unique within vets and owners. This means that the same email can both be used for a vet and for owner.
    //This is not a problem. Vets can also be owners with the same email and vice versa.
    @NotBlank
    @NotNull
    @Size(max = 254)
    @Email
    @Column(nullable = false) //unique per table: see @Table on Owner and Vet
    private String email;

    @NotBlank
    @NotNull
    @Size(max=20)
    private String phoneNumber;

    @NotBlank
    @NotNull
    @Size(max=100)
    private String firstName;

    @NotBlank
    @NotNull
    @Size(max=100)
    private String lastName;

    @NotNull
    @Past //rejects today and future dates. Makes sense as this is for birthdates lmao
    private LocalDate birthdate;

    //can be null if no photo is provided
    private String profilePhotoPath;

    @NotNull
    @Column(nullable = false)
    private String address;

    @NotNull
    @Column(nullable = false)
    private String postalCode;

    private Double lat;

    private Double lon;

    //Only the required fields. profilePhotoPath, lat and lon are optional and set with setters.
    protected Member(String username, String passwordHash, String email, String phoneNumber,
                     String firstName, String lastName, LocalDate birthdate,
                     String address, String postalCode) {
        super(username, passwordHash);
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthdate = birthdate;
        this.address = address;
        this.postalCode = postalCode;
    }
}
