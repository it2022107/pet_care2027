package com.example.pet_care.core.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

//Getters and setters come from Member and AppUser.
@Entity
@Table
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Owner extends Member {

    public Owner(String username, String passwordHash, String email, String phoneNumber,
                 String firstName, String lastName, LocalDate birthdate,
                 String address, String postalCode) {
        super(username, passwordHash, email, phoneNumber, firstName, lastName, birthdate, address, postalCode);
    }
}
