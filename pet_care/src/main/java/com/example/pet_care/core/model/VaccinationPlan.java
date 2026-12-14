package com.example.pet_care.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

//Analogws me tin prosvasi pou theloume na exoume sta pedia aytou to table
//mporoume na vgaloume to fetchType.LAZY wste kathe fora pou fortwnetai row aytou toy table,
//Na fortwnontai kai ta antistoixa tables/antikeimena pou kanei reference
@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VaccinationPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id")
    @NotNull
    private Pet pet;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    private Vet updatedByVet;

    @Enumerated(EnumType.STRING)
    @NotNull
    private VaccinationScheduleType scheduleType;

    //Changed only through registerDose() and stop().
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    //This field can hold 3 values STOPPED, COMPLETED OR ACTIVE
    private VaccinationScheduleStatus scheduleStatus = VaccinationScheduleStatus.ACTIVE;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VaccineType vaccine;

    //Changed only through registerDose() and stop().
    private LocalDate nextDueDate;

    @Setter
    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer intervalDays;   // days between doses, e.g. 21 for a puppy series, 365 for a yearly booster

    //This field is required when scheduleType = FIXED_DOSES
    //Is null when scheduleType = RECURRING
    private Integer totalDoses;

    //totalDoses must be null for RECURRING plans. nextDueDate is the date of the first dose.
    public VaccinationPlan(Pet pet, Vet createdByVet, VaccineType vaccine, VaccinationScheduleType scheduleType,
                           Integer intervalDays, Integer totalDoses, LocalDate nextDueDate) {
        this.pet = pet;
        this.updatedByVet = createdByVet;
        this.vaccine = vaccine;
        this.scheduleType = scheduleType;
        this.intervalDays = intervalDays;
        this.totalDoses = totalDoses;
        this.nextDueDate = nextDueDate;
    }


    public void registerDose(LocalDate administeredOn, long dosesGivenSoFar) {
        if (scheduleStatus != VaccinationScheduleStatus.ACTIVE)
            throw new IllegalStateException("Plan is not active");

        if (scheduleType == VaccinationScheduleType.FIXED_DOSES && dosesGivenSoFar >= totalDoses) {
            scheduleStatus = VaccinationScheduleStatus.COMPLETED;
            nextDueDate = null;
        } else {
            nextDueDate = administeredOn.plusDays(intervalDays);
        }
    }

    public void stop() {
        scheduleStatus = VaccinationScheduleStatus.STOPPED;
        nextDueDate = null;
    }
    @PrePersist
    @PreUpdate
    private void validate() {
        if (scheduleType == VaccinationScheduleType.FIXED_DOSES && (totalDoses == null || totalDoses < 1))
            throw new IllegalStateException("FIXED_DOSES plan needs totalDoses >= 1");
        if (scheduleType == VaccinationScheduleType.RECURRING && totalDoses != null)
            throw new IllegalStateException("RECURRING plan must not have totalDoses");
    }

}
