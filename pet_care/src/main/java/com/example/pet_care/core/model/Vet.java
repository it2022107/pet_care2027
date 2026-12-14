package com.example.pet_care.core.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table (
        name = "vet"

)

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vet extends Member {

    //Changed only through verify() and reject(), so no setter.
    @Enumerated(EnumType.STRING)
    @NotNull
    //its default value should be pending.
    private VetVerificationStatus verificationStatus = VetVerificationStatus.PENDING;

    //a vet can examine N species. A species can be examined by N vets
    //No setter: replacing the whole set breaks Hibernate's tracking. Use addSpecies/removeSpecies.
    @Getter(AccessLevel.NONE)
    @ElementCollection(targetClass = Species.class)
    @CollectionTable(name = "vet_species", joinColumns = @JoinColumn(name = "vet_id"))
    @Enumerated(EnumType.STRING)
    @NotEmpty
    //it is a set so as to not have the same species twice
    private Set<Species> species = new HashSet<>();

    public Vet(String username, String passwordHash, String email, String phoneNumber,
               String firstName, String lastName, LocalDate birthdate,
               String address, String postalCode, Set<Species> species) {
        super(username, passwordHash, email, phoneNumber, firstName, lastName, birthdate, address, postalCode);
        this.species.addAll(species);
    }

    //Read-only view. Changes go through addSpecies/removeSpecies.
    public Set<Species> getSpecies() {
        return Collections.unmodifiableSet(species);
    }

    public void addSpecies(Species s) {
        species.add(s);
    }

    public void removeSpecies(Species s) {
        species.remove(s);
    }

    public boolean treats(Species s) {
        return species.contains(s);
    }

    public void verify() {
        verificationStatus = VetVerificationStatus.VERIFIED;
    }

    public void reject() {
        verificationStatus = VetVerificationStatus.REJECTED;
    }
}
