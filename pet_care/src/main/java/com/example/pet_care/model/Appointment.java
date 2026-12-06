package com.example.pet_care.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    //Validation rule. Checked by @Valid in controllers and automatically by Hibernate before insert/update.
    @AssertTrue(message = "startsAt must be before endsAt")
    private boolean isTimeRangeValid() {
        if (startsAt == null || endsAt == null) {
            return true; //@NotNull on the fields reports this case
        }
        return startsAt.isBefore(endsAt);
    }

    //Changed only through confirm(), reject(), cancel(), markDone(), markNoShow(), expire().
    @NotNull
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.PENDING; //every appointment at creation is PENDING

    //can be left empty if owner does not write anything.
    @Setter
    private String ownerDescription;

    @Setter
    private String vetNotes;

    //No @NotNull: the value is filled by Hibernate on insert, so it is still null when a form is validated.
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    //When the owner submitted the appointment.
    //Used to determine when a pending appointment expires
    private LocalDateTime requestedAt;

    //This is not a field of the table.
    //This is a java-side view that tells hibernate to use the foreign key
    //defined in VaccinationDose.appointment.
    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "appointment")
    private List<VaccinationDose> vaccinationDose = new ArrayList<>();

    public Appointment(Pet pet, Vet vet, ServiceType serviceType, LocalDate date,
                       LocalTime startsAt, LocalTime endsAt, String ownerDescription) {
        this.pet = pet;
        this.vet = vet;
        this.serviceType = serviceType;
        this.date = date;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.ownerDescription = ownerDescription;
    }

    //Read-only view.
    public List<VaccinationDose> getVaccinationDose() {
        return Collections.unmodifiableList(vaccinationDose);
    }

    // ---- status transitions ----

    private static final Set<AppointmentStatus> OPEN =
            EnumSet.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);

    public void confirm() {
        changeStatus(AppointmentStatus.CONFIRMED, EnumSet.of(AppointmentStatus.PENDING));
    }

    public void reject() {
        changeStatus(AppointmentStatus.REJECTED, EnumSet.of(AppointmentStatus.PENDING));
    }

    public void expire() {
        changeStatus(AppointmentStatus.EXPIRED, EnumSet.of(AppointmentStatus.PENDING));
    }

    public void cancel() {
        changeStatus(AppointmentStatus.CANCELLED, OPEN);
    }

    public void markDone() {
        changeStatus(AppointmentStatus.DONE, EnumSet.of(AppointmentStatus.CONFIRMED));
    }

    public void markNoShow() {
        changeStatus(AppointmentStatus.NO_SHOW, EnumSet.of(AppointmentStatus.CONFIRMED));
    }

    public boolean isOpen() {
        return OPEN.contains(status);
    }

    private void changeStatus(AppointmentStatus newStatus, Set<AppointmentStatus> allowedFrom) {
        if (!allowedFrom.contains(status)) {
            throw new IllegalStateException("Cannot change appointment from " + status + " to " + newStatus);
        }
        status = newStatus;
    }
}
