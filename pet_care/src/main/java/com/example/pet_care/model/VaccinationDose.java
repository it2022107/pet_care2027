package com.example.pet_care.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.util.RouteMatcher;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table
public class VaccinationDose {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY ,optional = false)
    @JoinColumn(nullable = false)
    private Appointment appointment;

    @NotNull
    private BigDecimal doseAmountMl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VaccineType vaccineType;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Column(nullable = false)
    private VaccinationPlan vaccinationPlan;

    //can be null. Depends
    private String injectionSite;



}
