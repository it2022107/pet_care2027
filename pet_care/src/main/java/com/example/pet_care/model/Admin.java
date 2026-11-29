package com.example.pet_care.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

//WE WILL HAVE MULTIPLE ADMINS
@Entity
@Table
@NoArgsConstructor
public class Admin extends AppUser {

}
