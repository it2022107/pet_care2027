package com.example.pet_care.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_type_id", nullable = false)
    private ServiceType serviceType;

    @NotNull
    private LocalDate date;

    @NotNull
    private LocalTime startsAt;

    @NotNull
    private LocalTime endsAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.PENDING; //every appointment at creation is PENDING

    @NotNull
    //can be left empty if owner does not write anything.
    private String ownerDescription;

    private String vetNotes;

    @NotNull
    //When the owner submitted the appointment.
    //Used to determine when a pending appointment expires
    private LocalDateTime requestedAt;

    //This is not a field of the table.
    //This is a java-side view that tells hibernate to use the foreign key
    //defined in VaccinationDose.appointment.
    @OneToMany(mappedBy = "appointment")
    private List<VaccinationDose> vaccinationDose = new ArrayList<>();



}
