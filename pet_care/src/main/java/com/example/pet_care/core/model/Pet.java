package com.example.pet_care.core.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pet {

    @Id
    @GeneratedValue(strategy= GenerationType.SEQUENCE)
    private Long id;

    //A pet does not change owner, so no setter.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Owner owner;

    //No setter: vaccination plans depend on the species.
    @NotNull
    @Enumerated(EnumType.STRING)
    private Species species;

    @Setter
    @NotNull
    @NotBlank
    private String name;

    @Setter
    @Enumerated(EnumType.STRING)
    @NotNull
    private Sex sex;

    @Setter
    @Past
    private LocalDate birthdate;

    //Key of the photo in FileStorageService (see StorageKeys.petPhoto).
    //Can be null if no photo is provided (spec 3.1: the photo is optional).
    @Setter
    private String photoPath;

    //Set only through markDeleted().
    private Instant deletedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    public Pet(Owner owner, String name, Species species, Sex sex, LocalDate birthdate) {
        this.owner = owner;
        this.name = name;
        this.species = species;
        this.sex = sex;
        this.birthdate = birthdate;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void markDeleted() {
        if (deletedAt == null) {
            deletedAt = Instant.now();
        }
    }
}
