package com.example.pet_care.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

//Analogws me tin prosvasi pou theloume na exoume sta pedia aytou to table
//mporoume na vgaloume to fetchType.LAZY wste kathe fora pou fortwnetai row aytou toy table,
//Na fortwnontai kai ta antistoixa tables/antikeimena pou kanei reference
@Entity
@Table
public class VaccinationPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id")
    @NotNull
    private Pet pet;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    private Vet updatedByVet;

    @Enumerated(EnumType.STRING)
    @NotNull
    private ScheduleType scheduleType;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    private Vaccine vaccine;

    @NotNull
    //This gets the sum() value from the vaccinationDose table doseAmount field
    private BigDecimal totalDose;








}
