package com.example.pet_care.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table (
        name = "vet"

)

@Getter
@Setter
@NoArgsConstructor
public class Vet extends Member {

    @Enumerated(EnumType.STRING)
    @NotNull
    //its default value should be pending.
    private VetVerificationStatus verificationStatus = VetVerificationStatus.PENDING;

    //a vet can examine N species. A species can be examined by N vets
    @ElementCollection(targetClass = Species.class)
    @CollectionTable(name = "vet_species", joinColumns = @JoinColumn(name = "vet_id"))
    @Enumerated(EnumType.STRING)
    @NotNull
    //it is a set so as to not have the same species twice
    private Set<Species> species = new HashSet<>();

}
