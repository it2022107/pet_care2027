package com.example.pet_care.core.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

//WE WILL HAVE MULTIPLE ADMINS
//Getters and setters come from AppUser.
@Entity
@Table
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin extends AppUser {

    public Admin(String username, String passwordHash) {
        super(username, passwordHash);
    }
}
