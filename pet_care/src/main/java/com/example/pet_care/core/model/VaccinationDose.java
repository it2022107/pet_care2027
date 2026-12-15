package com.example.pet_care.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

//A dose is a medical record, so it has no setters once created.
@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VaccinationDose {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY ,optional = false)
    @JoinColumn(nullable = false)
    private Appointment appointment;

    @NotNull
    @Positive
    private BigDecimal doseAmountMl;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private VaccinationPlan vaccinationPlan;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VaccinationRoute route;

    //can be null. Depends
    private String injectionSite;

    public VaccinationDose(Appointment appointment, VaccinationPlan vaccinationPlan, BigDecimal doseAmountMl,
                           VaccinationRoute route, String injectionSite) {
        this.appointment = appointment;
        this.vaccinationPlan = vaccinationPlan;
        this.doseAmountMl = doseAmountMl;
        this.route = route;
        this.injectionSite = injectionSite;
    }
}
