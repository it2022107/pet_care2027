package com.example.pet_care.model;

import jakarta.persistence.*;

@Entity
@Table
public class VaccinationDose {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    private Appointment appointment;



}
