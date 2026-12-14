package com.example.pet_care.core.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table
//Removed the requiresPriorVisit
//Has to be reviewed.
//What do we do with urgent serviceTypes?
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServiceType {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Setter
    @NotNull
    @NotBlank
    @Column(unique = true)
    private String name;

    @Setter
    @NotNull
    @Positive
    private Integer defaultDurationMinutes;

    public ServiceType(String name, Integer defaultDurationMinutes) {
        this.name = name;
        this.defaultDurationMinutes = defaultDurationMinutes;
    }
}
