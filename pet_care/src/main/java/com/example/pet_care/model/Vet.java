package com.example.pet_care.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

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


}
