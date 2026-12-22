package com.example.pet_care.core.service.dto.request;

import com.example.pet_care.core.model.Days;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class DailyScheduleDTO {

    @NotNull
    private Days day;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;


}
