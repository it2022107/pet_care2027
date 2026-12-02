package com.example.pet_care.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table
//Removed the requiresPriorVisit
//Has to be reviewed.
//What do we do with urgent serviceTypes?
public class ServiceType {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @NotBlank
    @Column(unique = true)
    private String name;

    @NotNull
    @Positive
    private int defaultDurationMinutes;

}
