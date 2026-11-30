package com.example.pet_care.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table
//Removed the requiresPriorVisit
//Has to be reviewed.
//What do we do with urgent serviceTypes?
public class ServiceType {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(unique = true)
    private String name;

    @NotNull
    @NotBlank
    private int defaultDurationMinutes;

    @NotNull
    @NotBlank
    private boolean isUrgent;

    @NotNull
    @NotBlank
    private boolean requiresPriorVisit;





}
