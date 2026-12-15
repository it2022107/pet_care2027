package com.example.pet_care.core.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

//Getters and setters come from Member and AppUser.
@Entity
//Email is unique among owners only (a vet may use the same email). Named, see AppUser.
@Table(uniqueConstraints = @UniqueConstraint(name = Owner.UNIQUE_EMAIL, columnNames = "email"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Owner extends Member {

    public static final String UNIQUE_EMAIL = "uk_owner_email";

    public Owner(String username, String passwordHash, String email, String phoneNumber,
                 String firstName, String lastName, LocalDate birthdate,
                 String address, String postalCode) {
        super(username, passwordHash, email, phoneNumber, firstName, lastName, birthdate, address, postalCode);
    }
}
