package com.example.pet_care.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ScheduleException {
    @Id
    @GeneratedValue(strategy= GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private Vet vet;

    @Setter
    @NotNull
    @Column(nullable = false)
    private LocalDate date;

    //Can be null if vet is unavailable
    @Setter
    private LocalTime startTime;

    @Setter
    private LocalTime endTime;

    @Setter
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScheduleExceptionType type;

    //For UNAVAILABLE pass null for both times.
    public ScheduleException(Vet vet, LocalDate date, ScheduleExceptionType type, LocalTime startTime, LocalTime endTime) {
        this.vet = vet;
        this.date = date;
        this.type = type;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    //Validation rule. Checked by @Valid in controllers and automatically by Hibernate before insert/update.
    //UNAVAILABLE: the vet is off the whole day, so no times.
    //ALTERED_AVAILABILITY: both times are required and start must be before end.
    @AssertTrue(message = "UNAVAILABLE must have no times; ALTERED_AVAILABILITY needs startTime before endTime")
    private boolean isTimeRangeValid() {
        if (type == null) {
            return true; //@NotNull on type reports this case
        }
        return switch (type) {
            case UNAVAILABLE -> startTime == null && endTime == null;
            case ALTERED_AVAILABILITY -> startTime != null && endTime != null && startTime.isBefore(endTime);
        };
    }
}
