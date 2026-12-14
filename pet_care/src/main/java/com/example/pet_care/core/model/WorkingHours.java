package com.example.pet_care.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkingHours {
    @Id
    @GeneratedValue(strategy= GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private Vet vet;

    @Setter
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Days dayOfTheWeek;

    @Setter
    @NotNull
    @Column(nullable = false)
    private LocalTime startTime;

    @Setter
    @NotNull
    @Column(nullable = false)
    private LocalTime endTime;

    public WorkingHours(Vet vet, Days dayOfTheWeek, LocalTime startTime, LocalTime endTime) {
        this.vet = vet;
        this.dayOfTheWeek = dayOfTheWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    //Validation rule. Checked by @Valid in controllers and automatically by Hibernate before insert/update.
    @AssertTrue(message = "startTime must be before endTime")
    private boolean isTimeRangeValid() {
        if (startTime == null || endTime == null) {
            return true; //@NotNull on the fields reports this case
        }
        return startTime.isBefore(endTime);
    }
}
